package eu.weidenthaler.rtc_chat.signaling.websocket.inbound;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.weidenthaler.rtc_chat.signaling.messages.MessageHandler;
import eu.weidenthaler.rtc_chat.signaling.messages.SignalingMessage;
import eu.weidenthaler.rtc_chat.signaling.messages.SignalingMessageSimpleFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WebsocketMessageService {
    private final SignalingMessageSimpleFactory signalingMessageSimpleFactory;
    private final MessageHandlerRoutingService messageHandlerRoutingService;

    private WebsocketMessageService(SignalingMessageSimpleFactory signalingMessageSimpleFactory, MessageHandlerRoutingService messageHandlerRoutingService1) {
        this.signalingMessageSimpleFactory = signalingMessageSimpleFactory;
        this.messageHandlerRoutingService = messageHandlerRoutingService1;
    }

    public Optional<String> parseThenHandleMessage(String sessionId, String message) {
        SignalingMessage parsedMessage = signalingMessageSimpleFactory.parse(message);
        Optional<MessageHandler> messageHandler = messageHandlerRoutingService.getMessageHandler(parsedMessage);
        if (messageHandler.isEmpty()) return Optional.empty();

        Optional<SignalingMessage> response = messageHandler.get().handle(sessionId, parsedMessage);
        if (response.isEmpty()) return Optional.empty();
        else {
            try {
                return Optional.of(new ObjectMapper().writeValueAsString(response.get()));
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
