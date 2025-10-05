package eu.weidenthaler.rtc_chat.sfu.valueobject;

// source-side metadata — what the originating client actually used on the wire
public record SourceMediaInfo(
        StreamId sourceStreamId,
        int sourceSsrc,
        String sourceMsid,
        CodecFormat negotiatedCodec
) {}
