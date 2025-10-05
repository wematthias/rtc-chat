package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record PublicationDeactivatedEvent(
        String sessionId,
        String publicationId
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "publicationDeactivatedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=publicationDeactivatedEvent, sessionId=" + sessionId + ", publicationId=" + publicationId;
    }
}

