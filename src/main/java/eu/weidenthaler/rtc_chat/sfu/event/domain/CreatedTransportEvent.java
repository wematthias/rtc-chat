package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record CreatedTransportEvent(
        String transportId
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "createdTransportEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=createdTransportEvent, transportId=" + transportId;
    }
}

