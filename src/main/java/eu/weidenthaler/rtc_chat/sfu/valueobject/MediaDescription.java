package eu.weidenthaler.rtc_chat.sfu.valueobject;

public record MediaDescription(
        String mid,
        String mediaType,
        String direction,
        String protocol
) {}