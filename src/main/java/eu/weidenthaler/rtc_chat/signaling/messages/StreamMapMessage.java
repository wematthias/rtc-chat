package eu.weidenthaler.rtc_chat.signaling.messages;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StreamMapMessage implements SignalingMessage {

    public final static String type = "streamMap";
    public Map<String, Object> data;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public StreamMapMessage(Map<String, String> streamMap) {
        data = new HashMap<>();
        List<Map<String, String>> streamList = new ArrayList<>();
        for (Map.Entry<String, String> entry : streamMap.entrySet()) {
            Map<String, String> singleStream = new HashMap<>();
            singleStream.put("mid", entry.getKey());
            singleStream.put("origin", entry.getValue());
            streamList.add(singleStream);
        }
        data.put("streams", streamList);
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
