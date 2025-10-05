package eu.weidenthaler.rtc_chat.signaling.websocket.inbound;

import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConcurrentWebSocketSession;
import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConnectionRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Optional;

@Component
public class WebSocketEndpoint extends TextWebSocketHandler {

    private final static Logger logger = LogManager.getLogger(WebSocketEndpoint.class);
    private final WebsocketMessageService websocketMessageService;
    private final ConnectionRegistry connectionRegistry;

    private WebSocketEndpoint(WebsocketMessageService websocketMessageService, ConnectionRegistry connectionRegistry) {
        this.websocketMessageService = websocketMessageService;
        this.connectionRegistry = connectionRegistry;
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) { }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String sessionId = session.getId();
        String url = session.getUri().toString();
        connectionRegistry.registerSession(sessionId, new ConcurrentWebSocketSession(session));
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        logger.debug("Received text message via websocket: {}", message);
        String sessionId = session.getId();
        String payload = message.getPayload();
        Optional<String> response = websocketMessageService.parseThenHandleMessage(sessionId, payload);
        response.ifPresent(r -> {
            try {
                session.sendMessage(new TextMessage(r));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
