package eu.weidenthaler.rtc_chat.sfu.repository;

import eu.weidenthaler.rtc_chat.sfu.entity.Session;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MapSessionRepository implements SessionRepository {

    private final Map<String, Session> sessionMap;

    private MapSessionRepository() {
        sessionMap = new ConcurrentHashMap<>();
    }

    @Override
    public Optional<Session> findById(String id) {
        Session session = sessionMap.get(id);
        return Optional.ofNullable(session);
    }

    @Override
    public void save(String id, Session session) {
        sessionMap.put(id, session);
    }

    @Override
    public void remove(String id) {
        sessionMap.remove(id);
    }
}
