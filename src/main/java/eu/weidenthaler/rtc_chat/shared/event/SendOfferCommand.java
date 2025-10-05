package eu.weidenthaler.rtc_chat.shared.event;

import org.jetbrains.annotations.NotNull;

public record SendOfferCommand(
        String sessionId,
        String endpointId,
        String offer
    ) implements ApplicationEvent {


    @Override
    public String getType() {
        return "sendOfferCommand";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=sendOfferCommand, sessionId=" + sessionId + ", endpointId=" + endpointId;
    }
}

