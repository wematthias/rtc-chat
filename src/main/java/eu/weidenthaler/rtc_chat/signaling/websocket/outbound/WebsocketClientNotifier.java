package eu.weidenthaler.rtc_chat.signaling.websocket.outbound;

import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConcurrentWebSocketSession;
import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConnectionInfo;
import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConnectionRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;

import java.io.IOException;
import java.util.Optional;

@Component
public class WebsocketClientNotifier implements ClientNotifier {

    private final static Logger logger = LogManager.getLogger(WebsocketClientNotifier.class);
    private final ConnectionRegistry connectionRegistry;

    public WebsocketClientNotifier(ConnectionRegistry connectionRegistry) {
        this.connectionRegistry = connectionRegistry;
    }

    @Override
    public void notify(String sessionId, String message) {
        Optional<ConnectionInfo> optionalConnectionInfo = connectionRegistry.getById(sessionId);
        if (optionalConnectionInfo.isPresent()) {
            ConcurrentWebSocketSession session = optionalConnectionInfo.get().session();
            if (!session.isOpen()) {
                return;
            }

            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                logger.warn("Failed to send websocket message to {}: {}", sessionId, e.getMessage(), e);
                try {
                    session.close();
                } catch (Exception ignore) {}
                connectionRegistry.remove(sessionId);
            }
        }
    }
}
