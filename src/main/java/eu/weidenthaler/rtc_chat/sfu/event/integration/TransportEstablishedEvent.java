package eu.weidenthaler.rtc_chat.sfu.event.integration;

import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;
import eu.weidenthaler.rtc_chat.shared.event.ApplicationEvent;
import org.jetbrains.annotations.NotNull;

public record TransportEstablishedEvent(
        TransportId transportId
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "transportEstablishedEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=transportEstablishedEvent, transportId=" + transportId;
    }
}

