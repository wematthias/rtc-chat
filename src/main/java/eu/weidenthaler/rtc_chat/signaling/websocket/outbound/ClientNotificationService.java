package eu.weidenthaler.rtc_chat.signaling.websocket.outbound;

public interface ClientNotificationService {
    void notify(String sessionId, String message);
}
