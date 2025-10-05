package eu.weidenthaler.rtc_chat.signaling.websocket.outbound;

import org.springframework.stereotype.Service;

@Service
public class WebsocketNotificationService implements ClientNotificationService {

    private final ClientNotifier clientNotifier;

    public WebsocketNotificationService(ClientNotifier clientNotifier) {
        this.clientNotifier = clientNotifier;
    }

    @Override
    public void notify(String sessionId, String message) {
        clientNotifier.notify(sessionId, message);
    }
}
