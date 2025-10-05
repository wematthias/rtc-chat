package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record CreatedSessionEvent(
        String sessionId
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "createdSessionEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=createdSessionEvent, sessionId=" + sessionId;
    }
}

