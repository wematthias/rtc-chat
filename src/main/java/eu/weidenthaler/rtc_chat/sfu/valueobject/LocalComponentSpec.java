package eu.weidenthaler.rtc_chat.sfu.valueobject;

import java.util.List;
import java.util.Optional;

//// codec representation; offered formats list will use this
//public record CodecFormat(int payloadType, String codecName, Map<String,String> parameters) {}

// local-side spec used by this transport (what this transport uses in its own SDP)
public record LocalComponentSpec(
        ComponentId componentId,
        String localMid,
        ComponentDirection direction,
        List<CodecFormat> offeredCodecs,          // what we advertise toward the peer
        Optional<CodecFormat> negotiatedCodec,    // selected after answer processing
        Optional<Integer> localSsrc,                           // if this transport sends packets, the SSRC it uses
        Optional<Integer> remoteSsrc,                           // if this transport sends packets, the SSRC it uses
        Optional<String> msid                               // local msid (often derived from source msid)
) {
    public LocalComponentSpec withNegotiatedCodec(CodecFormat codec) {
        return new LocalComponentSpec(componentId, localMid, direction, offeredCodecs, Optional.of(codec), localSsrc, remoteSsrc, msid);
    }

    public LocalComponentSpec withLocalSsrc(int newSsrc) {
        return new LocalComponentSpec(componentId, localMid, direction, offeredCodecs, negotiatedCodec, Optional.of(newSsrc), remoteSsrc, msid);
    }

    public LocalComponentSpec withRemoteSsrc(int newSsrc) {
        return new LocalComponentSpec(componentId, localMid, direction, offeredCodecs, negotiatedCodec, localSsrc, Optional.of(newSsrc), msid);
    }

    public LocalComponentSpec withMsid(String newMsid) {
        return new LocalComponentSpec(componentId, localMid, direction, offeredCodecs, negotiatedCodec, localSsrc, remoteSsrc, Optional.of(newMsid));
    }
}