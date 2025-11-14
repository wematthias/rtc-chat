package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report;

import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

public class SenderInfo {
    private final int timestampMsw;
    private final int timestampLsw;
    private final int rtpTimestamp;
    private final int packetCount;
    private final int octetCount;

    public static class Builder {
        private int timestampMsw;
        private int timestampLsw;
        private int rtpTimestamp;
        private int packetCount;
        private int octetCount;

        public Builder timestampMsw(int timestampMsw) {
            this.timestampMsw = timestampMsw;
            return this;
        }

        public Builder timestampLsw(int timestampLsw) {
            this.timestampLsw = timestampLsw;
            return this;
        }

        public Builder rtpTimestamp(int rtpTimestamp) {
            this.rtpTimestamp = rtpTimestamp;
            return this;
        }

        public Builder packetCount(int packetCount) {
            this.packetCount = packetCount;
            return this;
        }

        public Builder octetCount(int octetCount) {
            this.octetCount = octetCount;
            return this;
        }

        public SenderInfo build() {
            return new SenderInfo(this);
        }
    }

    private SenderInfo(Builder builder) {
        timestampMsw = builder.timestampMsw;
        timestampLsw = builder.timestampLsw;
        rtpTimestamp = builder.rtpTimestamp;
        packetCount = builder.packetCount;
        octetCount = builder.octetCount;
    }

    public byte[] getMessage() {
        ByteBuilder bb = new ByteBuilder(20);
        bb.setInt(0, 32, timestampMsw);
        bb.setInt(32, 64, timestampLsw);
        bb.setInt(64, 96, rtpTimestamp);
        bb.setInt(96, 128, packetCount);
        bb.setInt(128, 160, octetCount);
        return bb.get();
    }

    public int getTimestampMsw() {
        return timestampMsw;
    }

    public int getTimestampLsw() {
        return timestampLsw;
    }

    public int getRtpTimestamp() {
        return rtpTimestamp;
    }

    public int getPacketCount() {
        return packetCount;
    }

    public int getOctetCount() {
        return octetCount;
    }
}
