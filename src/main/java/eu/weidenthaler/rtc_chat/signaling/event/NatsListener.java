package eu.weidenthaler.rtc_chat.signaling.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.weidenthaler.rtc_chat.shared.event.*;
import eu.weidenthaler.rtc_chat.signaling.event.application.NotifyClientOfferCommand;
import eu.weidenthaler.rtc_chat.signaling.event.domain.*;
import eu.weidenthaler.rtc_chat.signaling.messages.OfferMessage;
import eu.weidenthaler.rtc_chat.signaling.service.SignalingService;
import eu.weidenthaler.rtc_chat.signaling.websocket.outbound.ClientNotificationService;
import io.nats.client.Dispatcher;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class NatsListener {

    @Value("${nats.subject}")
    private String natsSubject;
    private final String natsGroup = "signalingGroup";

    private final Dispatcher dispatcher;
    private final SignalingService signalingService;
    private final ClientNotificationService clientNotificationService;
    private final ObjectMapper objectMapper;
    private final Map<String, Class<?>> eventMappings;
    private final static Logger logger = LogManager.getLogger(NatsListener.class);

    public NatsListener(Dispatcher dispatcher, SignalingService signalingService, ClientNotificationService clientNotificationService) {
        this.dispatcher = dispatcher;
        this.signalingService = signalingService;
        this.clientNotificationService = clientNotificationService;
        objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        eventMappings = new HashMap<>();
        eventMappings.put("joinedEvent", JoinedEvent.class);
        eventMappings.put("leftEvent", LeftEvent .class);
        eventMappings.put("sendOfferCommand", SendOfferCommand.class);
        eventMappings.put("sendTurnCredentialCommand", SendTurnCredentialCommand.class);
        eventMappings.put("sendStreamMapCommand", SendStreamMapCommand.class);
        eventMappings.put("notifyClientOfferCommand", NotifyClientOfferCommand.class);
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
            if (event instanceof JoinedEvent joinedEvent) {
                logger.debug("Received joined event: " + joinedEvent);
                signalingService.broadcastParticipantList(joinedEvent.room());
            } else if (event instanceof LeftEvent leftEvent) {
                logger.debug("Received left event: " + leftEvent);
            } else if (event instanceof SendOfferCommand sendOfferCommand) {
                logger.debug("Received sendOfferCommand event: " + sendOfferCommand);
                signalingService.processCreatedOffer(sendOfferCommand.sessionId(), sendOfferCommand.endpointId(), sendOfferCommand.offer());
            } else if (event instanceof SendTurnCredentialCommand sendTurnCredentialCommand) {
                logger.debug("Received sendTurnCredentialCommand event: " + sendTurnCredentialCommand);
                signalingService.processTurnCredential(sendTurnCredentialCommand.sessionId(), sendTurnCredentialCommand.endpointId(), sendTurnCredentialCommand.turnCredential());
            } else if (event instanceof SendStreamMapCommand sendStreamMapCommand) {
                logger.debug("Received sendStreamMapCommand event: " + sendStreamMapCommand);
                signalingService.processStreamMap(sendStreamMapCommand.sessionId(), sendStreamMapCommand.endpointId(), sendStreamMapCommand.streamMap());
            } else if (event instanceof NotifyClientOfferCommand notifyClientOfferCommand) {
                logger.debug("Received notifyClientOfferCommand event: " + notifyClientOfferCommand);
                clientNotificationService.notify(notifyClientOfferCommand.connectionId(), new OfferMessage(notifyClientOfferCommand.content()).toJson());
            }
        });
    }
}
