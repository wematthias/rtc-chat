package eu.weidenthaler.rtc_chat.signaling.messages;

import eu.weidenthaler.rtc_chat.signaling.service.SignalingService;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class JoinHandler implements MessageHandler {
    private static final String TYPE = "join";
    private final SignalingService signalingService;

    private JoinHandler(SignalingService signalingService) {
        this.signalingService = signalingService;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public Optional<SignalingMessage> handle(String connectionId, SignalingMessage message) {
        if (!(message instanceof JoinMessage joinMessage)) return Optional.empty();

        String roomId = joinMessage.getData();
        signalingService.joinRoom(connectionId, roomId);
        return Optional.empty();
    }
}
