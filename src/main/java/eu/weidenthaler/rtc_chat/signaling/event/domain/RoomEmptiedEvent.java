package eu.weidenthaler.rtc_chat.signaling.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record RoomEmptiedEvent(
        String room
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "roomEmptiedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=roomEmptiedEvent, room=" + room;
    }
}
