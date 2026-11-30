package ru.autoservice.jakarta.messaging;

import jakarta.jms.Message;
import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.StringReader;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import ru.autoservice.domain.RepairStatus;

record ChangeMessage(UUID id, OffsetDateTime at, String operation, String entityType,
                     long entityId, boolean completed, JsonObject details) {
    private static final Logger LOG = Logger.getLogger(ChangeMessage.class.getName());
    private static final Set<String> OPERATIONS = Set.of("INSERT", "UPDATE", "DELETE");
    private static final Set<String> ENTITY_TYPES = Set.of("CAR", "REPAIR");

    static Optional<ChangeMessage> read(Message message) {
        if (!(message instanceof TextMessage text)) {
            LOG.warning("Ignoring catalog event with an unsupported JMS message type");
            return Optional.empty();
        }
        try (var reader = Json.createReader(new StringReader(text.getText()))) {
            JsonObject body = reader.readObject();
            String operation = body.getString("operation");
            String type = body.getString("entityType");
            long id = body.getJsonNumber("entityId").longValueExact();
            if (body.getJsonNumber("schemaVersion").intValueExact() != 1 || !OPERATIONS.contains(operation)
                    || !ENTITY_TYPES.contains(type) || id < 1) {
                throw new IllegalArgumentException("Invalid event envelope");
            }
            JsonObject before = snapshot(body, "before", !operation.equals("INSERT"), type, id);
            JsonObject after = snapshot(body, "after", !operation.equals("DELETE"), type, id);
            boolean completed = type.equals("REPAIR") && after != null
                && after.getString("status").equals("COMPLETED")
                && (before == null || !before.getString("status").equals("COMPLETED"));
            if (completed != body.getBoolean("repairCompleted")) {
                throw new IllegalArgumentException("Invalid completion flag");
            }
            return Optional.of(new ChangeMessage(UUID.fromString(body.getString("eventId")),
                OffsetDateTime.parse(body.getString("occurredAt")), operation, type, id, completed, body));
        } catch (JMSException ex) {
            throw new IllegalStateException("Cannot read JMS message", ex);
        } catch (IllegalArgumentException | DateTimeParseException | JsonException
                 | ClassCastException | NullPointerException | ArithmeticException ex) {
            LOG.warning("Ignoring malformed catalog event: " + ex.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    private static JsonObject snapshot(JsonObject body, String key, boolean required, String type, long id) {
        if (!required) {
            if (body.containsKey(key)) {
                throw new IllegalArgumentException("Unexpected snapshot");
            }
            return null;
        }
        JsonObject snapshot = body.getJsonObject(key);
        if (snapshot.getJsonNumber("id").longValueExact() != id) {
            throw new IllegalArgumentException("Snapshot identifier does not match event");
        }
        var fields = type.equals("CAR") ? Set.of("plate", "make", "model", "ownerName")
                                        : Set.of("title", "description", "status");
        for (String field : fields) {
            if (!snapshot.containsKey(field) || snapshot.get(field).getValueType() != JsonValue.ValueType.STRING
                    || snapshot.getString(field).isBlank()) {
                throw new IllegalArgumentException("Invalid snapshot field");
            }
        }
        if (type.equals("REPAIR")) {
            RepairStatus.valueOf(snapshot.getString("status"));
            if (snapshot.getJsonNumber("carId").longValueExact() < 1) {
                throw new IllegalArgumentException("Invalid car identifier");
            }
        }
        return snapshot;
    }
}
