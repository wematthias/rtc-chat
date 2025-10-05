package eu.weidenthaler.rtc_chat.shared.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.nats.client.Connection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EventPublisher {

    @Value("${nats.subject}")
    private String natsSubject;

    private final Connection natsConnection;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final static Logger logger = LogManager.getLogger(EventPublisher.class);

    public EventPublisher(Connection natsConnection) {
        this.natsConnection = natsConnection;
    }

    public void publishDomainEvent(DomainEvent event) {
        logger.debug("Sending domain message: " + event.getType());
        publishMessage(event);
    }

    public void publishApplicationEvent(ApplicationEvent event) {
        logger.debug("Sending application message: " + event.getType());
        publishMessage(event);
    }

    public void publishMessage(Object message) {
        byte[] messageBytes;
        try {
            messageBytes = objectMapper.writeValueAsBytes(message);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
        natsConnection.publish(natsSubject, messageBytes);
    }
}
