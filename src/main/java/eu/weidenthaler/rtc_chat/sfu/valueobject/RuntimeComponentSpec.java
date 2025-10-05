package eu.weidenthaler.rtc_chat.sfu.valueobject;

import java.util.Optional;

public record RuntimeComponentSpec(
        ComponentId componentId,
        String mid,
        ComponentDirection direction,
        CodecFormat negotiatedCodec,
        Optional<Integer> localSsrc,
        Optional<Integer> remoteSsrc,
        Optional<String> remoteMsid
) {}
