package eu.weidenthaler.rtc_chat.sfu.service;

import eu.weidenthaler.rtc_chat.sfu.entity.Session;
import eu.weidenthaler.rtc_chat.sfu.event.domain.*;
import eu.weidenthaler.rtc_chat.shared.event.EventPublisher;
import eu.weidenthaler.rtc_chat.shared.event.SendStreamMapCommand;
import eu.weidenthaler.rtc_chat.sfu.repository.SessionRepository;
import eu.weidenthaler.rtc_chat.sfu.valueobject.*;
import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final EventPublisher eventPublisher;
    private final TransportInterface transportInterface;
    private final SessionPolicy sessionPolicy;

    public SessionService(SessionRepository sessionRepository, EventPublisher eventPublisher, TransportInterface transportInterface, SessionPolicy sessionPolicy) {
        this.sessionRepository = sessionRepository;
        this.eventPublisher = eventPublisher;
        this.transportInterface = transportInterface;
        this.sessionPolicy = sessionPolicy;
    }

    public String createSession(String id) {
        Session session = new Session(id);
        sessionRepository.save(session.getId(), session);
        for (DomainEvent event : session.pullEvents()) {
            eventPublisher.publishDomainEvent(event);
        }
        return session.getId();
    }

    public void addEndpoint(String sessionId, String endpointId) {
        Optional<Session> optionalSession = sessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) return;
        Session session = optionalSession.get();
        TransportId transportId = session.addEndpoint(endpointId);
        sessionRepository.save(session.getId(), session);
        for (DomainEvent event : session.pullEvents()) {
            eventPublisher.publishDomainEvent(event);
            if (event instanceof AddedEndpointEvent addedEndpointEvent) {
                transportInterface.createTransport(transportId);
            }
        }
        sessionPolicy.ensureAllEndpointsConsume(session);
    }

    public void deleteEndpoint(String sessionId, String endpointId) {
        Optional<Session> optionalSession = sessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) return;
        Session session = optionalSession.get();
        session.deleteEndpoint(endpointId);
        sessionRepository.save(session.getId(), session);
        for (DomainEvent event : session.pullEvents()) {
            eventPublisher.publishDomainEvent(event);
        }
    }

    public void addPublication(String sessionId, String endpointId, String type) {
        Optional<Session> optionalSession = sessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) return;
        Session session = optionalSession.get();
        session.addPublication(endpointId, type);
        sessionRepository.save(session.getId(), session);
        for (DomainEvent event : session.pullEvents()) {
            eventPublisher.publishDomainEvent(event);
        }
    }

    public void addPublicationTransport(String sessionId, String endpointId, TransportId transportId, String publicationId) {
        Optional<Session> optionalSession = sessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) return;
        Session session = optionalSession.get();
        Optional<PublicationSpec> publicationSpec = session.getPublicationSpec(publicationId);
        if (publicationSpec.isEmpty()) return;
        transportInterface.createPublicationTransport(sessionId, endpointId, transportId, publicationSpec.get());
        sessionRepository.save(session.getId(), session);
        for (DomainEvent event : session.pullEvents()) {
            eventPublisher.publishDomainEvent(event);
        }
    }

    public void addConsumerTransport(String sessionId, String endpointId, TransportId transportId, String consumerId) {
        Optional<Session> optionalSession = sessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) return;
        Session session = optionalSession.get();
        Optional<ConsumerSpec> consumerSpec = session.getConsumerSpec(consumerId);
        if (consumerSpec.isEmpty()) return;
        Optional<PublicationSpec> publicationSpec = session.getPublicationSpec(consumerSpec.get().publicationId());
        if (publicationSpec.isEmpty()) return;
        TransportId publicationTransportId = new TransportId(sessionId, publicationSpec.get().publisherEndpointId());
        transportInterface.createConsumerTransport(sessionId, endpointId, transportId, publicationTransportId, publicationSpec.get(), consumerSpec.get());
        sessionRepository.save(session.getId(), session);
        for (DomainEvent event : session.pullEvents()) {
            eventPublisher.publishDomainEvent(event);
        }
    }

    public void routingStarted(String sessionId, List<String> publicationIds, List<String> consumerIds) {
        Optional<Session> optionalSession = sessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) return;
        Session session = optionalSession.get();
        session.routingStarted(publicationIds, consumerIds);
        sessionPolicy.ensureAllEndpointsConsume(session);
        sessionRepository.save(session.getId(), session);
        for (DomainEvent event : session.pullEvents()) {
            eventPublisher.publishDomainEvent(event);
        }
        broadcastMidOriginMap(sessionId);
    }

    public void handlePublicationDeactivated(String sessionId, String publicationId) {
        Optional<Session> optionalSession = sessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) return;
        Session session = optionalSession.get();
        sessionRepository.save(session.getId(), session);
        for (DomainEvent event : session.pullEvents()) {
            eventPublisher.publishDomainEvent(event);
        }
    }

    public void handlePublicationRemoved(String sessionId, String publicationId, String publicationEndpointId, Map<String, String> endpointConsumers, TransportId publicationTransportId) {
        transportInterface.removePublicationTransport(sessionId, publicationEndpointId, publicationId, publicationTransportId);
        for (Map.Entry<String, String> entry : endpointConsumers.entrySet()) {
            TransportId consumerTransportId = new TransportId(sessionId, entry.getKey());
            transportInterface.removeConsumerTransport(sessionId, entry.getKey(), entry.getValue(), consumerTransportId);
        }
    }

    private void broadcastMidOriginMap(String sessionId) {
        Optional<Session> optionalSession = sessionRepository.findById(sessionId);
        if (optionalSession.isEmpty()) return;
        Session session = optionalSession.get();
        List<String> publicationIds = session.getActivePublicationIds();
        List<PublicationSpec> publicationSpecs = publicationIds.stream().map(session::getPublicationSpec).filter(Optional::isPresent).map(Optional::get).toList();
        List<String> consumerIds = session.getActiveConsumerIds();
        List<ConsumerSpec> consumerSpecs = consumerIds.stream().map(session::getConsumerSpec).filter(Optional::isPresent).map(Optional::get).toList();

        Map<String, String> publicationEndpoint = new HashMap<>();
        for (PublicationSpec ps : publicationSpecs) {
            publicationEndpoint.put(ps.publisherEndpointId(), ps.publicationId());
        }

        Map<String, Map<String, String>> endpointMidOrigin = new HashMap<>();
        for (ConsumerSpec consumerSpec : consumerSpecs) {
            Map<String, String> midOrigin = endpointMidOrigin.computeIfAbsent(consumerSpec.subscriberEndpointId(), _ -> new HashMap<>());
            Optional<String> mid = transportInterface.getConsumerMid(new TransportId(sessionId, consumerSpec.subscriberEndpointId()), consumerSpec.id());
            if (mid.isEmpty()) continue;
            midOrigin.put(mid.get(), publicationEndpoint.get(consumerSpec.publicationId()));
        }
        for (PublicationSpec publicationSpec : publicationSpecs) {
            Map<String, String> midOrigin = endpointMidOrigin.computeIfAbsent(publicationSpec.publisherEndpointId(), _ -> new HashMap<>());
            Optional<String> mid = transportInterface.getPublicationMid(new TransportId(sessionId, publicationSpec.publisherEndpointId()), publicationSpec.publicationId());
            if (mid.isEmpty()) continue;
            midOrigin.put(mid.get(), publicationSpec.publisherEndpointId());
        }
        endpointMidOrigin.forEach(
                (endpointId, midOriginMap) -> eventPublisher.publishApplicationEvent(new SendStreamMapCommand(sessionId, endpointId, midOriginMap))
        );
    }
}
