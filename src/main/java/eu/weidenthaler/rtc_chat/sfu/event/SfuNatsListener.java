package eu.weidenthaler.rtc_chat.sfu.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.weidenthaler.rtc_chat.sfu.event.domain.*;
import eu.weidenthaler.rtc_chat.sfu.event.integration.DtlsHandshakeSuccessfulEvent;
import eu.weidenthaler.rtc_chat.sfu.event.integration.RoutingStartedEvent;
import eu.weidenthaler.rtc_chat.sfu.event.integration.TransportEstablishedEvent;
import eu.weidenthaler.rtc_chat.sfu.service.SessionService;
import eu.weidenthaler.rtc_chat.sfu.service.TransportInterface;
import eu.weidenthaler.rtc_chat.sfu.utils.SdpParse;
import eu.weidenthaler.rtc_chat.sfu.utils.SessionDescriptionProtocol;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;
import eu.weidenthaler.rtc_chat.shared.event.*;
import io.nats.client.Dispatcher;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.sdp.SdpException;
import java.util.HashMap;
import java.util.Map;

@Component
public class SfuNatsListener {

    @Value("${nats.subject}")
    private String natsSubject;
    private final String natsGroup = "sfuGroup";

    private final Dispatcher dispatcher;
    private final SessionService sessionService;
    private final TransportInterface transportInterface;
    private final ObjectMapper objectMapper;
    private final Map<String, Class<?>> eventMappings;
    private final static Logger logger = LogManager.getLogger(SfuNatsListener.class);

    public SfuNatsListener(Dispatcher dispatcher, SessionService sessionService, TransportInterface transportInterface) {
        this.dispatcher = dispatcher;
        this.sessionService = sessionService;
        this.transportInterface = transportInterface;
        objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        eventMappings = new HashMap<>();
        eventMappings.put("processAnswerCommand", ProcessAnswerCommand.class);
        eventMappings.put("addStreamCommand", AddStreamCommand.class);
        eventMappings.put("createRoomCommand", CreateRoomCommand.class);
        eventMappings.put("joinRoomCommand", JoinRoomCommand.class);
        eventMappings.put("createdSessionEvent", CreatedSessionEvent.class);
        eventMappings.put("preparedOfferEvent", PreparedOfferEvent.class);
        eventMappings.put("answerAppliedEvent", AnswerAppliedEvent.class);
        eventMappings.put("transportEstablishedEvent", TransportEstablishedEvent.class);
        eventMappings.put("readyForDtlsEvent", ReadyForDtlsEvent.class);
        eventMappings.put("syncStreamEvent", SyncStreamEvent.class);
        eventMappings.put("dtlsHandshakeSuccessfulEvent", DtlsHandshakeSuccessfulEvent.class);
        eventMappings.put("publicationAddedEvent", PublicationAddedEvent.class);
        eventMappings.put("consumerAddedEvent", ConsumerAddedEvent.class);
        eventMappings.put("routingStartedEvent", RoutingStartedEvent.class);
        eventMappings.put("publicationDeactivatedEvent", PublicationDeactivatedEvent.class);
        eventMappings.put("publicationRemovedEvent", PublicationRemovedEvent.class);
    }

    private Object deserialize(String json) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(json);
        String typeField = root.get("type").asText();
        logger.trace("Deserialize: type=" + typeField);
        Class<?> type = eventMappings.get(typeField);
        if (type == null) {
            return null;
        }
        return objectMapper.treeToValue(root, type);
    }

    @PostConstruct
    public void subscribe() {
        dispatcher.subscribe(natsSubject, natsGroup, message -> {
            String json = new String(message.getData());
            Object event;
            try {
                event = deserialize(json);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException(e);
            }
            if (event instanceof CreateRoomCommand createRoomCommand) {
                logger.debug("Received createRoomCommand event: " + createRoomCommand);
                sessionService.createSession(createRoomCommand.roomId());
            } else if (event instanceof JoinRoomCommand joinRoomCommand) {
                logger.debug("Received joinRoomCommand event: " + joinRoomCommand);
                sessionService.addEndpoint(joinRoomCommand.room(), joinRoomCommand.newParticipant());
            } else if (event instanceof AddStreamCommand addStreamCommand) {
                logger.debug("Received addStreamCommand event: " + addStreamCommand);
                sessionService.addPublication(addStreamCommand.roomId(), addStreamCommand.participantId(), "video");
            } else if (event instanceof ProcessAnswerCommand processAnswerCommand) {
                logger.debug("Received processAnswerCommand event: " + processAnswerCommand);
                SessionDescriptionProtocol answer;
                try {
                    answer = SdpParse.parse(processAnswerCommand.content());
                } catch (SdpException e) {
                    throw new IllegalArgumentException(e);
                }
                TransportId transportId = new TransportId(processAnswerCommand.roomId(), processAnswerCommand.participantId());
                transportInterface.receiveAnswer(processAnswerCommand.roomId(), processAnswerCommand.participantId(), transportId, answer);
            } else if (event instanceof TransportEstablishedEvent transportEstablishedEvent) {
                logger.debug("Received transportEstablishedEvent event: " + transportEstablishedEvent);
                transportInterface.transportEstablished(transportEstablishedEvent.transportId().sessionId(), transportEstablishedEvent.transportId().endpointId(), transportEstablishedEvent.transportId());
            } else if (event instanceof DtlsHandshakeSuccessfulEvent dtlsHandshakeSuccessfulEvent) {
                logger.debug("Received dtlsHandshakeSuccessful event: " + dtlsHandshakeSuccessfulEvent);
                transportInterface.handleDtlsHandshakeSuccessfulEvent(dtlsHandshakeSuccessfulEvent.sessionId(), dtlsHandshakeSuccessfulEvent.endpointId());
            } else if (event instanceof PublicationAddedEvent publicationAddedEvent) {
                logger.debug("Received publicationAdded event: " + publicationAddedEvent);
                TransportId transportId = new TransportId(publicationAddedEvent.sessionId(), publicationAddedEvent.endpointId());
                sessionService.addPublicationTransport(publicationAddedEvent.sessionId(), publicationAddedEvent.endpointId(), transportId, publicationAddedEvent.publicationId());
            } else if (event instanceof ConsumerAddedEvent consumerAddedEvent) {
                logger.debug("Received consumerAdded event: " + consumerAddedEvent);
                TransportId transportId = new TransportId(consumerAddedEvent.sessionId(), consumerAddedEvent.endpointId());
                sessionService.addConsumerTransport(consumerAddedEvent.sessionId(), consumerAddedEvent.endpointId(), transportId, consumerAddedEvent.consumerId());
            } else if (event instanceof RoutingStartedEvent routingStartedEvent) {
                logger.debug("Received routingStarted event: " + routingStartedEvent);
                sessionService.routingStarted(routingStartedEvent.sessionId(), routingStartedEvent.publicationIds(), routingStartedEvent.consumerIds());
            } else if (event instanceof PublicationDeactivatedEvent publicationDeactivatedEvent) {
                logger.debug("Received publicationDeactivated event: " + publicationDeactivatedEvent);
                sessionService.handlePublicationDeactivated(publicationDeactivatedEvent.sessionId(), publicationDeactivatedEvent.publicationId());
            } else if (event instanceof PublicationRemovedEvent publicationRemovedEvent) {
                logger.debug("Received publicationRemoved event: " + publicationRemovedEvent);
                TransportId publicationTransportId = new TransportId(publicationRemovedEvent.sessionId(), publicationRemovedEvent.publicationEndpointId());
                sessionService.handlePublicationRemoved(publicationRemovedEvent.sessionId(), publicationRemovedEvent.publicationId(), publicationRemovedEvent.publicationEndpointId(), publicationRemovedEvent.endpointConsumers(), publicationTransportId);
            }
        });
    }
}
