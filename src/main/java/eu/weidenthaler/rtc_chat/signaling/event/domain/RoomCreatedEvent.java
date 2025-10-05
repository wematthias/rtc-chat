package eu.weidenthaler.rtc_chat.signaling.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;

public record RoomCreatedEvent(
        String room
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "roomCreatedEvent";
    }

    @Override
    public String toString() {
        return "Event type=roomCreatedEvent, room=" + room;
    }
}
