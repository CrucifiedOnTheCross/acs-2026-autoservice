package ru.autoservice.jakarta.messaging;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.jms.JMSConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.Topic;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.io.StringReader;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import ru.autoservice.jakarta.CatalogChange;

@ApplicationScoped
public class ChangePublisher {
    @Inject
    @JMSConnectionFactory("java:/JmsXA")
    private JMSContext context;

    @Resource(lookup = "java:/jms/topic/AutoServiceChanges")
    private Topic changes;

    public void publish(@Observes CatalogChange change) {
        try (Jsonb jsonb = JsonbBuilder.create()) {
            var body = Json.createObjectBuilder()
                .add("schemaVersion", 1)
                .add("eventId", UUID.randomUUID().toString())
                .add("occurredAt", OffsetDateTime.now(ZoneOffset.UTC).toString())
                .add("operation", change.operation())
                .add("entityType", change.entityType())
                .add("entityId", change.entityId())
                .add("repairCompleted", change.repairCompleted());
            if (change.before() != null) {
                body.add("before", snapshot(jsonb, change.before()));
            }
            if (change.after() != null) {
                body.add("after", snapshot(jsonb, change.after()));
            }
            context.createProducer().send(changes,
                context.createTextMessage(body.build().toString()));
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot publish catalog change", ex);
        }
    }

    private static JsonObject snapshot(Jsonb jsonb, Object value) {
        try (var reader = Json.createReader(new StringReader(jsonb.toJson(value)))) {
            return reader.readObject();
        }
    }
}
