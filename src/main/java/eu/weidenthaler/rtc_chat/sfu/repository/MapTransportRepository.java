package eu.weidenthaler.rtc_chat.sfu.repository;

import eu.weidenthaler.rtc_chat.sfu.infra.transport.Transport;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MapTransportRepository implements TransportRepository {

    private final Map<String, Transport> transportMap;

    private MapTransportRepository() {
        transportMap = new ConcurrentHashMap<>();
    }

    @Override
    public Optional<Transport> findById(String id) {
        Transport transport = transportMap.get(id);
        return Optional.ofNullable(transport);
    }

    @Override
    public void save(String id, Transport transport) {
        transportMap.put(id, transport);
    }

    @Override
    public void remove(String id) {
        transportMap.remove(id);
    }
}
