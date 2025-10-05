package eu.weidenthaler.rtc_chat.signaling.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record OfferReceivedEvent(
        String roomId,
        String participantId
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "offerReceivedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=offerReceivedEvent, room=" + roomId + ", participant=" + participantId;
    }
}
