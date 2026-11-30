package ru.autoservice.jakarta.messaging;

import jakarta.annotation.Resource;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.mail.Message.RecipientType;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@MessageDriven(activationConfig = {
    @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/jms/topic/AutoServiceChanges"),
    @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic"),
    @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
    @ActivationConfigProperty(propertyName = "clientId", propertyValue = "autoservice-notifications"),
    @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "notifications"),
    @ActivationConfigProperty(propertyName = "maxSession", propertyValue = "1")
})
public class NotificationListener implements MessageListener {
    @Resource(lookup = "java:/mail/AutoService")
    private Session mail;

    @Override
    public void onMessage(Message message) {
        ChangeMessage.read(message).filter(ChangeMessage::completed).ifPresent(this::send);
    }

    private void send(ChangeMessage event) {
        String recipients = System.getProperty("autoservice.mail.recipients", "dispatcher@example.test");
        try {
            var email = new MimeMessage(mail);
            email.setFrom(new InternetAddress(System.getProperty("autoservice.mail.from", "autoservice@example.test")));
            email.setRecipients(RecipientType.TO, InternetAddress.parse(recipients, true));
            email.setSubject("Ремонт по заявке № " + event.entityId() + " завершён", "UTF-8");
            var repair = event.details().getJsonObject("after");
            email.setText("Работа: " + repair.getString("title")
                + "\nОписание: " + repair.getString("description")
                + "\nАвтомобиль № " + repair.getJsonNumber("carId")
                + "\nСобытие: " + event.id(), "UTF-8");
            Transport.send(email);
        } catch (MessagingException ex) {
            throw new IllegalStateException("Cannot send the completion notification", ex);
        }
    }
}
