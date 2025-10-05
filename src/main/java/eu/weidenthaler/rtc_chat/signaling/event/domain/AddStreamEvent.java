package eu.weidenthaler.rtc_chat.signaling.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record AddStreamEvent(
        String roomId,
        String participantId,
        List<String> participants
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "addStreamEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=addStreamEvent, room=" + roomId + ", participant=" + participantId + ", participants=" + participants;
    }
}
