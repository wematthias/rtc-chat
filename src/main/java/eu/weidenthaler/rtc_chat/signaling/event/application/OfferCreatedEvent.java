package eu.weidenthaler.rtc_chat.signaling.event.application;

import eu.weidenthaler.rtc_chat.shared.event.ApplicationEvent;
import org.jetbrains.annotations.NotNull;

public record OfferCreatedEvent(
        String roomId,
        String participantId,
        String content
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "offerCreatedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=offerCreatedEvent, room=" + roomId + ", participant=" + participantId;
    }
}
