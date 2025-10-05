package eu.weidenthaler.rtc_chat.sfu.infra.transport;

import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TransportRepository {
    private final Map<TransportId, Transport> transports;

    private TransportRepository() {
        transports = new ConcurrentHashMap<>();
    }

    public Optional<Transport> findById(TransportId id) {
        Transport transport = transports.get(id);
        return Optional.ofNullable(transport);
    }

    public void save(TransportId id, Transport transport) {
        transports.put(id, transport);
    }

    public void remove(TransportId id) {
        transports.remove(id);
    }
}
