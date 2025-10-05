package eu.weidenthaler.rtc_chat.signaling.messages;

import eu.weidenthaler.rtc_chat.signaling.service.SignalingService;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LeaveHandler implements MessageHandler {
    private static final String TYPE = "leave";
    private final SignalingService signalingService;

    private LeaveHandler(SignalingService signalingService) {
        this.signalingService = signalingService;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public Optional<SignalingMessage> handle(String connectionId, SignalingMessage message) {
        if (!(message instanceof LeaveMessage leaveMessage)) return Optional.empty();

        signalingService.leaveRoom(connectionId);
        return Optional.empty();
    }
}
