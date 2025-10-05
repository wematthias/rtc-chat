package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record AnswerAppliedEvent(
        String sessionId,
        String endpointId
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "answerAppliedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=answerAppliedEvent, sessionId=" + sessionId + ", endpointId=" + endpointId;
    }
}

