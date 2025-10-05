package eu.weidenthaler.rtc_chat.signaling.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record LeftEvent(
        String room,
        String formerParticipant,
        List<String> participants
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "leftEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=leftEvent, room=" + room + ", formerParticipant=" + formerParticipant + ", participants=" + participants;
    }
}
