package eu.weidenthaler.rtc_chat.signaling.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record AnswerReceivedEvent(
        String roomId,
        String participantId,
        List<String> participants
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "answerReceivedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=answerReceivedEvent, room=" + roomId + ", participant=" + participantId + ", participants=" + participants;
    }
}
