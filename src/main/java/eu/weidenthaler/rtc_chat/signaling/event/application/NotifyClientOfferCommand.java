package eu.weidenthaler.rtc_chat.signaling.event.application;

import eu.weidenthaler.rtc_chat.shared.event.ApplicationEvent;
import org.jetbrains.annotations.NotNull;

public record NotifyClientOfferCommand(
        String connectionId,
        String content
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "notifyClientOfferCommand";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=notifyClientOfferCommand, connectionId=" + connectionId;
    }
}
