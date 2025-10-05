package eu.weidenthaler.rtc_chat.sfu.event.integration;

import eu.weidenthaler.rtc_chat.shared.event.ApplicationEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record RoutingStartedEvent(
        String sessionId,
        String endpointId,
        List<String> publicationIds,
        List<String> consumerIds
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "routingStartedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=routingStartedEvent, sessionId=" + sessionId + ", endpointId=" + endpointId + ", publicationIds=" + publicationIds + ", consumerIds=" + consumerIds;
    }
}

