package eu.weidenthaler.rtc_chat.sfu.valueobject;

// Uniquely identifies a stream inside a session
public record StreamId(
    String sourceEndpointId,
    String sourceMid
) {
    public StreamId addSourceMid(String sourceMid) {
        return new StreamId(sourceEndpointId, sourceMid);
    }
}

