package eu.weidenthaler.rtc_chat.signaling.messages;

import eu.weidenthaler.rtc_chat.signaling.service.SignalingService;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AnswerHandler implements MessageHandler {
    private static final String TYPE = "answer";
    private final SignalingService signalingService;

    private AnswerHandler(SignalingService signalingService) {
        this.signalingService = signalingService;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public Optional<SignalingMessage> handle(String connectionId, SignalingMessage message) {
        if (!(message instanceof AnswerMessage answerMessage)) return Optional.empty();

        String content = answerMessage.getData();
        signalingService.receiveAnswer(connectionId, content);
        return Optional.empty();
    }
}
