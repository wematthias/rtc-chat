package eu.weidenthaler.rtc_chat.signaling.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record JoinedEvent(
        String room,
        String newParticipant,
        List<String> participants
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "joinedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=joinedEvent" + ", room=" + room + ", newParticipant=" + newParticipant + ", participants=" + participants;
    }
}

