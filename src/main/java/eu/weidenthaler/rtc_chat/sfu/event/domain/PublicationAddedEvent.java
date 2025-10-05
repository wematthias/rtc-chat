package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record PublicationAddedEvent(
        String sessionId,
        String endpointId,
        String publicationId
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "publicationAddedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=publicationAddedEvent, sessionId=" + sessionId + ", endpointId=" + endpointId + ", publicationId=" + publicationId;
    }
}

