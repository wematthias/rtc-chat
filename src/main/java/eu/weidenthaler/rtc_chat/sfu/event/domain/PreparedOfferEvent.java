package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportSpec;
import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record PreparedOfferEvent(
        String sessionId,
        String endpointId,
        TransportSpec transportSpec
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "preparedOfferEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=preparedOfferEvent, sessionId=" + sessionId + ", endpointId=" + endpointId + ", transportSpec=" + transportSpec;
    }
}

