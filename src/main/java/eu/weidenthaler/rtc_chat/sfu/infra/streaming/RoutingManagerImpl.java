package eu.weidenthaler.rtc_chat.sfu.infra.streaming;

import eu.weidenthaler.rtc_chat.sfu.infra.dtls.DtlsHandshakeResult;
import eu.weidenthaler.rtc_chat.sfu.service.RoutingManager;
import eu.weidenthaler.rtc_chat.sfu.valueobject.RuntimeTransportSpec;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RoutingManagerImpl implements RoutingManager {

    private final RoutingSessionRepository routingSessionRepository;
    private final ReaderFactory readerFactory;
    private final WriterFactory writerFactory;

    public RoutingManagerImpl(RoutingSessionRepository routingSessionRepository, ReaderFactory readerFactory, WriterFactory writerFactory) {
        this.routingSessionRepository = routingSessionRepository;
        this.readerFactory = readerFactory;
        this.writerFactory = writerFactory;
    }

    @Override
    public void startRouting(String sessionId, String transportId, RuntimeTransportSpec transportSpec, DtlsHandshakeResult handshake) {
        RoutingSession session = routingSessionRepository.getOrCreate(sessionId);
        Reader reader = readerFactory.create(transportId, transportSpec, handshake);
        Writer writer = writerFactory.create(transportId, transportSpec, handshake);
        session.addReader(transportId, reader);
        session.addWriter(transportId, writer);
        session.startWriter(transportId);
        session.startReader(transportId);
    }

    @Override
    public void stopRouting(String sessionId, String transportId) {
        Optional<RoutingSession> session = routingSessionRepository.find(sessionId);
        if (session.isEmpty()) return;
        session.get().stopReader(transportId);
        session.get().stopWriter(transportId);
        session.get().removeReader(transportId);
        session.get().removeWriter(transportId);
        if (session.get().getTransportCount() == 0) {
            routingSessionRepository.remove(sessionId);
        }
    }
}
