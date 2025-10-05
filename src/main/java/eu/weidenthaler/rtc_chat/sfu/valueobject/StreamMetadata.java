package eu.weidenthaler.rtc_chat.sfu.valueobject;

public record StreamMetadata(
        int ssrc,
        String msid
) {
    public StreamMetadata setSsrc(int ssrc) {
        return new StreamMetadata(ssrc, msid);
    }

    public StreamMetadata setMsid(String msid) {
        return new StreamMetadata(ssrc, msid);
    }
}
