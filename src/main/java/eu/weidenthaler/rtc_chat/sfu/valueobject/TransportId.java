package eu.weidenthaler.rtc_chat.sfu.valueobject;

public record TransportId(
        String sessionId,
        String endpointId
) {}
