package eu.weidenthaler.rtc_chat.signaling.websocket.repository;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConnectionRegistry {
    private final Map<String, ConnectionInfo> connections = new ConcurrentHashMap<>();

    public void registerSession(String sessionId, ConcurrentWebSocketSession session) {
        connections.put(sessionId, new ConnectionInfo(session));
    }

    public void addRoomAndParticipant(String sessionId, String roomId, String participantId) {
        connections.computeIfPresent(sessionId, (id, info) -> info.addRoomAndParticipant(roomId, participantId));
    }

    public Optional<ConnectionInfo> findByRoomAndParticipant(String roomId, String participantId) {
        return connections.values().stream()
                .filter(ci -> ci.roomId().equals(roomId) && ci.participantId().equals(participantId))
                .findFirst();
    }

    public Optional<String> findConnectionIdByRoomAndParticipant(String roomId, String participantId) {
        Optional<Map.Entry<String, ConnectionInfo>> firstMatch = connections.entrySet().stream()
                .filter(
                    e -> e.getValue().roomId() != null
                            && e.getValue().roomId().equals(roomId)
                            && e.getValue().participantId() != null
                            && e.getValue().participantId().equals(participantId)).findFirst();
        return firstMatch.map(Map.Entry::getKey);
    }

    public Optional<ConnectionInfo> getById(String sessionId) {
        return Optional.ofNullable(connections.get(sessionId));
    }

    public Map<String, ConnectionInfo> findByRoomId(String roomId) {
        Map<String, ConnectionInfo> result = new HashMap<>();
        for (Map.Entry<String, ConnectionInfo> entry : connections.entrySet()) {
            if (entry.getValue().roomId() != null && entry.getValue().roomId().equals(roomId)) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    public void remove(String connectionId) {
        connections.remove(connectionId);
    }
}

