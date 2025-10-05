package eu.weidenthaler.rtc_chat.shared.event;

import org.jetbrains.annotations.NotNull;

public record SendTurnCredentialCommand(
        String sessionId,
        String endpointId,
        String turnCredential
    ) implements ApplicationEvent {


    @Override
    public String getType() {
        return "sendTurnCredentialCommand";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=sendTurnCredentialCommand, sessionId=" + sessionId + ", endpointId=" + endpointId;
    }
}
