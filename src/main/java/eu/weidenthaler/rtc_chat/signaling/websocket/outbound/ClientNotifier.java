package eu.weidenthaler.rtc_chat.signaling.websocket.outbound;

public interface ClientNotifier {
    void notify(String sessionId, String message);
}
