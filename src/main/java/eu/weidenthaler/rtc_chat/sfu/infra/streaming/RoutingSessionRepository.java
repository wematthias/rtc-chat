package eu.weidenthaler.rtc_chat.sfu.infra.streaming;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RoutingSessionRepository {

    private final Map<String, RoutingSession> sessions;

    public RoutingSessionRepository() {
        sessions = new ConcurrentHashMap<>();
    }

    public Optional<RoutingSession> find(String id) {
        return Optional.ofNullable(sessions.get(id));
    }

    public RoutingSession getOrCreate(String id) {
        return sessions.computeIfAbsent(id, _ -> new RoutingSession());
    }

    public void remove(String id) {
        sessions.remove(id);
    }
}
