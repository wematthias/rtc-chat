package eu.weidenthaler.rtc_chat.sfu.valueobject;

public record ConsumerSpec(
        String id,
        String subscriberEndpointId,
        String publicationId,
        String type,
        String state
) {}
