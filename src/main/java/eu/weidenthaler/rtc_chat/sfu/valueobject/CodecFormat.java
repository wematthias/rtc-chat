package eu.weidenthaler.rtc_chat.sfu.valueobject;

public record CodecFormat(
        int payloadType,
        String codecString
) {}
