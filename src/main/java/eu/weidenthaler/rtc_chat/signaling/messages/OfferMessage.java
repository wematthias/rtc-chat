package eu.weidenthaler.rtc_chat.signaling.messages;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class OfferMessage implements SignalingMessage {

    public final static String type = "offer";
    public String data;

    public OfferMessage(String data) {
        this.data = data;
    }

    @Override
    public String getType() {
        return type;
    }

    public String toJson() {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
