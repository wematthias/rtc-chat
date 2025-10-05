package eu.weidenthaler.rtc_chat.signaling.messages;

import java.util.Optional;

public interface MessageHandler {

    String getType();
    Optional<SignalingMessage> handle(String sessionId, SignalingMessage message);
}
