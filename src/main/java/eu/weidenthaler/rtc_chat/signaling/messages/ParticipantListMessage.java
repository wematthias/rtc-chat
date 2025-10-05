package eu.weidenthaler.rtc_chat.signaling.messages;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.weidenthaler.rtc_chat.signaling.valueobject.ParticipantSummary;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ParticipantListMessage implements SignalingMessage {

    public final static String type = "participantList";
    public Map<String, Object> data;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public ParticipantListMessage(String selfId, List<ParticipantSummary> participantSummaries) {
        Map<String, Object> data = new HashMap<>();
        data.put("self", selfId);
        data.put("participants", participantSummaries);
        this.data = data;
    }

    @Override
    public String getType() {
        return type;
    }

    public String toJson() {
        try {
            return objectMapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
