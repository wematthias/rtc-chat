package eu.weidenthaler.rtc_chat.sfu.infra.ice;

import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AgentRepository {
    private final Map<TransportId, ConnectionAgent> agents;

    private AgentRepository() {
        agents = new ConcurrentHashMap<>();
    }

    public Optional<ConnectionAgent> findById(TransportId id) {
        ConnectionAgent agent = agents.get(id);
        return Optional.ofNullable(agent);
    }

    public void save(TransportId id, ConnectionAgent agent) {
        agents.put(id, agent);
    }

    public void remove(TransportId id) {
        agents.remove(id);
    }
}
