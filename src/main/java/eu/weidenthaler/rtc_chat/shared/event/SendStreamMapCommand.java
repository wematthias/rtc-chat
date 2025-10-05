package eu.weidenthaler.rtc_chat.shared.event;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record SendStreamMapCommand(
        String sessionId,
        String endpointId,
        Map<String, String> streamMap
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "sendStreamMapCommand";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=sendStreamMapCommand, sessionId=" + sessionId + ", endpointId=" + endpointId;
    }
}

