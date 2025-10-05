package eu.weidenthaler.rtc_chat.sfu.infra.transport;

import eu.weidenthaler.rtc_chat.sfu.event.integration.RoutingStartedEvent;
import eu.weidenthaler.rtc_chat.shared.event.EventPublisher;
import eu.weidenthaler.rtc_chat.shared.event.SendOfferCommand;
import eu.weidenthaler.rtc_chat.sfu.infra.dtls.DtlsHandshakeResult;
import eu.weidenthaler.rtc_chat.sfu.service.*;
import eu.weidenthaler.rtc_chat.sfu.utils.SessionDescriptionProtocol;
import eu.weidenthaler.rtc_chat.sfu.valueobject.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TransportService implements TransportInterface {

    private final TransportRepository transportRepository;
    private final IceTransportInterface iceTransportInterface;
    private final EventPublisher eventPublisher;
    private final DtlsHandshake dtlsHandshake;
    private final DtlsHandshakeResultRepository dtlsHandshakeResultRepository;
    private final RoutingManager routingManager;

    public TransportService(TransportRepository transportRepository, IceTransportInterface iceTransportInterface, EventPublisher eventPublisher, DtlsHandshake dtlsHandshake, DtlsHandshakeResultRepository dtlsHandshakeResultRepository, RoutingManager routingManager) {
        this.transportRepository = transportRepository;
        this.iceTransportInterface = iceTransportInterface;
        this.eventPublisher = eventPublisher;
        this.dtlsHandshake = dtlsHandshake;
        this.dtlsHandshakeResultRepository = dtlsHandshakeResultRepository;
        this.routingManager = routingManager;
    }

    @Override
    public void createTransport(TransportId transportId) {
        Transport transport = new Transport(transportId);
        iceTransportInterface.createTransport(transportId);
        transportRepository.save(transport.getId(), transport);
    }

    @Override
    public void createPublicationTransport(String sessionId, String endpointId, TransportId transportId, PublicationSpec publicationSpec) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return;
        String id = transport.get().addPublicationComponent(publicationSpec.publicationId(), publicationSpec.type());
        //pubConMap.put(transportId + ":" + publicationSpec.publicationId(), transportId);
        //publicationMap.put(transportId + ":" + id, publicationSpec.publicationId());

        String offer = iceTransportInterface.getOffer(transport.get().getId(), transport.get().getTransportSpec());
        eventPublisher.publishApplicationEvent(new SendOfferCommand(sessionId, endpointId, offer));
        transportRepository.save(transport.get().getId(), transport.get());
    }

    @Override
    public void receiveAnswer(String sessionId, String endpointId, TransportId transportId, SessionDescriptionProtocol answer) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return;
        transport.get().applySdpAnswer(answer);
        if (transport.get().needsPreparation()) {
            iceTransportInterface.applyAnswer(transportId, answer);
        }
        restartIfEstablished(sessionId, endpointId, transportId);
    }

    private void restartIfEstablished(String sessionId, String endpointId, TransportId transportId) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty() || !transport.get().isEstablished()) return;
        restartRouting(sessionId, endpointId, transportId);
    }

    // Triggered by TransportEstablishedEvent
    @Override
    public void transportEstablished(String sessionId, String endpointId, TransportId transportId) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return;

        Optional<DtlsHandshakeResult> handshakeResult = dtlsHandshake.performHandshake(transportId);
        if (handshakeResult.isEmpty()) {
            throw new IllegalStateException("DTLS handshake result is empty, transportId=" + transportId);
        }
        dtlsHandshakeResultRepository.put(transportId, handshakeResult.get());
        transport.get().setEstablished(true);
        //sfuEventPublisher.publishApplicationEvent(new DtlsHandshakeSuccessfulEvent(sessionId, endpointId));
        restartIfEstablished(sessionId, endpointId, transportId);
    }

    @Override
    public void handleDtlsHandshakeSuccessfulEvent(String sessionId, String endpointId) {
        // instead directly called restartRouting
    }

    @Override
    public void createConsumerTransport(String sessionId, String endpointId, TransportId transportId, TransportId publicationTransportId, PublicationSpec publicationSpec, ConsumerSpec consumerSpec) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return;
        Optional<Transport> publicationTransport = transportRepository.findById(publicationTransportId);
        if (publicationTransport.isEmpty()) return;

        Optional<String> publicationMid = publicationTransport.get().getMidForPublication(publicationSpec.publicationId());
        if (publicationMid.isEmpty()) return;

        Optional<TransportComponent> publicationComponent = publicationTransport.get().getComponentByMid(publicationMid.get());
        if (publicationComponent.isEmpty()
                || publicationComponent.get().localSpec().negotiatedCodec().isEmpty()
                || publicationComponent.get().localSpec().remoteSsrc().isEmpty()) return;
        String consumerId = consumerSpec.id();
        String mid = transport.get().addConsumerComponent(consumerId, consumerSpec.type(), publicationComponent.get().localSpec().negotiatedCodec().get(), publicationComponent.get().localSpec().remoteSsrc().get());

        String offer = iceTransportInterface.getOffer(transport.get().getId(), transport.get().getTransportSpec());
        eventPublisher.publishApplicationEvent(new SendOfferCommand(sessionId, endpointId, offer));
        transportRepository.save(transport.get().getId(), transport.get());
    }

    @Override
    public void removePublicationTransport(String sessionId, String publicationId, String endpointId, TransportId transportId) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return;

        Optional<String> mid = transport.get().getMidForPublication(publicationId);
        if (mid.isEmpty()) return;
        transport.get().removeComponent(mid.get());
        String offer = iceTransportInterface.getOffer(transport.get().getId(), transport.get().getTransportSpec());
        eventPublisher.publishApplicationEvent(new SendOfferCommand(sessionId, endpointId, offer));
        transportRepository.save(transport.get().getId(), transport.get());
    }

    @Override
    public void removeConsumerTransport(String sessionId, String endpointId, String consumerId, TransportId transportId) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return;

        Optional<String> mid = transport.get().getMidForConsumer(consumerId);
        if (mid.isEmpty()) return;
        transport.get().removeComponent(mid.get());
        String offer = iceTransportInterface.getOffer(transport.get().getId(), transport.get().getTransportSpec());
        eventPublisher.publishApplicationEvent(new SendOfferCommand(sessionId, endpointId, offer));
        transportRepository.save(transport.get().getId(), transport.get());
    }

    private void restartRouting(String sessionId, String endpointId, TransportId transportId) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return;
        RuntimeTransportSpec runtimeSpec = transport.get().toRuntimeSpec();
        Optional<DtlsHandshakeResult> handshakeResult = dtlsHandshakeResultRepository.get(transportId);
        if (handshakeResult.isEmpty()) {
            throw new IllegalStateException("Restart Routing: DTLS handshake result is empty, transportId=" + transportId);
        }
        routingManager.stopRouting(sessionId, endpointId);
        routingManager.startRouting(sessionId, endpointId, runtimeSpec, handshakeResult.get());

        //List<String> publishedMidIds = runtimeSpec.components().stream().filter(c -> c.direction().equals(ComponentDirection.RECEIVE)).map(d -> transportId + ":" + d.mid()).toList();
        //List<String> consumerMidIds = runtimeSpec.components().stream().filter(c -> c.direction().equals(ComponentDirection.SEND)).map(d -> transportId + ":" + d.mid()).toList();
        List<String> publishedMidIds = runtimeSpec.components().stream().filter(c -> c.direction().equals(ComponentDirection.RECEIVE)).map(RuntimeComponentSpec::mid).toList();
        List<String> consumerMidIds = runtimeSpec.components().stream().filter(c -> c.direction().equals(ComponentDirection.SEND)).map(RuntimeComponentSpec::mid).toList();

        List<String> publicationIds = publishedMidIds.stream().map(mid -> transport.get().getPublicationForMid(mid)).filter(Optional::isPresent).map(Optional::get).toList();
        List<String> consumerIds = consumerMidIds.stream().map(mid -> transport.get().getConsumerForMid(mid)).filter(Optional::isPresent).map(Optional::get).toList();

        eventPublisher.publishApplicationEvent(new RoutingStartedEvent(sessionId, endpointId, publicationIds, consumerIds));
    }

    @Override
    public Optional<String> getPublicationMid(TransportId transportId, String publicationId) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return Optional.empty();
        return transport.get().getMidForPublication(publicationId);
    }

    @Override
    public Optional<String> getConsumerMid(TransportId transportId, String consumerId) {
        Optional<Transport> transport = transportRepository.findById(transportId);
        if (transport.isEmpty()) return Optional.empty();
        return transport.get().getMidForConsumer(consumerId);
    }
}
