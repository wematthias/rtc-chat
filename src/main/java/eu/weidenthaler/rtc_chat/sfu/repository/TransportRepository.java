package eu.weidenthaler.rtc_chat.sfu.repository;

import eu.weidenthaler.rtc_chat.sfu.infra.transport.Transport;

import java.util.Optional;

public interface TransportRepository {
    Optional<Transport> findById(String id);

    void save(String id, Transport transport);

    void remove(String id);
}
