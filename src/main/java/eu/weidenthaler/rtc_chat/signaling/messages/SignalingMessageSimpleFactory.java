package eu.weidenthaler.rtc_chat.signaling.messages;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SignalingMessageSimpleFactory {

    @Autowired
    private ObjectMapper mapper;

    public SignalingMessage parse(String message) {
        try {
            JsonNode node = mapper.readTree(message);
            switch (node.get("type").asText()) {
                case "offer":
                    return new OfferMessage(node.get("data").asText());
                case "join":
                    return new JoinMessage(node.get("data").asText());
                case "leave":
                    return new LeaveMessage(node.get("data").asText());
                case "answer":
                    return new AnswerMessage(node.get("data").asText());
                case "addStream":
                    return new AddStreamMessage(node.get("data").asText());
                case "removeStream":
                    return new RemoveStreamMessage(node.get("data").asText());
            }
            throw new IllegalArgumentException("Signaling message type is unknown.");
        } catch (IOException e) {
            throw new IllegalArgumentException("Signaling message format is unknown. " + e);
        }
    }
}
