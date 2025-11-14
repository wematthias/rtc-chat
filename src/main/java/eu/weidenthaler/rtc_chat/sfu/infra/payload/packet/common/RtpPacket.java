package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.common;

import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

import java.util.ArrayList;
import java.util.List;

public class RtpPacket {

    private static int VERSION = 2;
    private static int PADDING = 0;
    private static int EXTENSION = 0;
    private final int marker;
    private final int pt;
    private final int sequenceNumber;
    private final int timestamp;
    private final int ssrc;
    private final List<Integer> csrc;
    private final byte[] payload;

    public static class Builder {
        private int marker;
        private int pt;
        private int sequenceNumber;
        private int timestamp;
        private int ssrc;
        private List<Integer> csrc = new ArrayList<>();
        private byte[] payload;

        public Builder marker(int marker) {
            this.marker = marker;
            return this;
        }

        public Builder pt(int pt) {
            this.pt = pt;
            return this;
        }

        public Builder sequenceNumber(int sequenceNumber) {
            this.sequenceNumber = sequenceNumber;
            return this;
        }

        public Builder timestamp(int timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder ssrc(int ssrc) {
            this.ssrc = ssrc;
            return this;
        }

        public Builder csrc(List<Integer> csrc) {
            this.csrc = new ArrayList<>(csrc);
            return this;
        }

        public Builder payloadCopy(byte[] payload) {
            this.payload = payload != null ? payload.clone() : null;
            return this;
        }

        public Builder payload(byte[] payload) {
            this.payload = payload;
            return this;
        }

        public RtpPacket build() {
            return new RtpPacket(this);
        }
    }

    private RtpPacket(Builder builder) {
        this.marker = builder.marker;
        this.pt = builder.pt;
        this.sequenceNumber = builder.sequenceNumber;
        this.timestamp = builder.timestamp;
        this.ssrc = builder.ssrc;
        this.csrc = List.copyOf(builder.csrc);
        this.payload = builder.payload;
    }

    public byte[] getMessage() {
        ByteBuilder bb = new ByteBuilder(12 + 4 * csrc.size() + payload.length);
        bb.setInt(0, 2, VERSION);
        bb.setInt(2, 3, PADDING);
        bb.setInt(3, 4, EXTENSION);
        bb.setInt(4, 8, csrc.size());
        bb.setInt(8, 9, marker);
        bb.setInt(9, 16, pt);
        bb.setInt(16, 32, sequenceNumber);
        bb.setInt(32, 64, timestamp);
        bb.setInt(64, 96, ssrc);
        for (int i = 0; i < csrc.size(); i++) {
            bb.setInt(96 + 32 * i, 128 + 32 * i, csrc.get(i));
        }
        bb.setBytes(96 + 32 * csrc.size(), 96 + 32 * csrc.size() + 8 * payload.length, payload);
        return bb.get();
    }

    public int getMarker() { return marker; }
    public int getPt() { return pt; }
    public int getSequenceNumber() { return sequenceNumber; }
    public int getTimestamp() { return timestamp; }
    public int getSsrc() { return ssrc; }
    public List<Integer> getCsrc() { return csrc; }
    public byte[] getPayload() { return payload; }
}
