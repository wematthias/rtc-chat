package eu.weidenthaler.rtc_chat.signaling.event.application;

import eu.weidenthaler.rtc_chat.shared.event.ApplicationEvent;
import org.jetbrains.annotations.NotNull;

public record RoomDeletedEvent(
        String roomId
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "roomDeletedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=roomDeletedEvent, room=" + roomId;
    }
}
