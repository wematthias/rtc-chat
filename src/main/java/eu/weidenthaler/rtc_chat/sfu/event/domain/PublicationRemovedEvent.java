package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record PublicationRemovedEvent(
        String sessionId,
        String publicationEndpointId,
        String publicationId,
        Map<String, String> endpointConsumers
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "publicationRemovedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=publicationRemovedEvent, sessionId=" + sessionId + ", publicationId=" + publicationId + ", publicationEndpointId=" + publicationEndpointId + ", endpointConsumers=" + endpointConsumers;
    }
}

