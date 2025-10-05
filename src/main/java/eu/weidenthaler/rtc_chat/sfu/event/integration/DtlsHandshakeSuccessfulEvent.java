package eu.weidenthaler.rtc_chat.sfu.event.integration;

import eu.weidenthaler.rtc_chat.shared.event.ApplicationEvent;
import org.jetbrains.annotations.NotNull;

public record DtlsHandshakeSuccessfulEvent(
        String sessionId,
        String endpointId
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "dtlsHandshakeSuccessfullEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=dtlsHandshakeSuccessfullEvent, sessionId=" + sessionId + ", endpointId=" + endpointId;
    }
}

