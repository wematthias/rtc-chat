package eu.weidenthaler.rtc_chat.signaling.messages;

import eu.weidenthaler.rtc_chat.signaling.service.SignalingService;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AddStreamHandler implements MessageHandler {
    private static final String TYPE = "addStream";
    private final SignalingService signalingService;

    private AddStreamHandler(SignalingService signalingService) {
        this.signalingService = signalingService;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public Optional<SignalingMessage> handle(String connectionId, SignalingMessage message) {
        if (!(message instanceof AddStreamMessage addStreamMessage)) return Optional.empty();

        signalingService.addStream(connectionId);
        return Optional.empty();
    }
}
