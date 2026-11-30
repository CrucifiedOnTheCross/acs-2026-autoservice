package ru.autoservice.jakarta.messaging;

import jakarta.annotation.Resource;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import java.sql.SQLException;
import javax.sql.DataSource;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/topic/AutoServiceChanges"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic"),
    @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
    @ActivationConfigProperty(propertyName = "clientId", propertyValue = "autoservice-audit"),
    @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "audit"),
    @ActivationConfigProperty(propertyName = "maxSession", propertyValue = "1")
})
public class AuditListener implements MessageListener {
    @Resource(lookup = "java:jboss/datasources/AutoServiceDS")
    private DataSource dataSource;

    @Override
    public void onMessage(Message message) {
        ChangeMessage.read(message).ifPresent(this::record);
    }

    private void record(ChangeMessage event) {
        String sql = """
            MERGE INTO change_log (event_id, occurred_at, operation, entity_type, entity_id, details)
            KEY (event_id) VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, event.id().toString());
            statement.setObject(2, event.at());
            statement.setString(3, event.operation());
            statement.setString(4, event.entityType());
            statement.setLong(5, event.entityId());
            statement.setString(6, event.details().toString());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Cannot write the catalog audit", ex);
        }
    }
}
