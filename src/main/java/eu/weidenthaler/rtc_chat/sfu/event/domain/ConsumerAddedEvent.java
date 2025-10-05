package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record ConsumerAddedEvent(
        String sessionId,
        String endpointId,
        String consumerId,
        String publicationId
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "consumerAddedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=consumerAddedEvent, sessionId=" + sessionId + ", endpointId=" + endpointId + ", consumerId=" + consumerId + ", publicationId=" + publicationId;
    }
}

