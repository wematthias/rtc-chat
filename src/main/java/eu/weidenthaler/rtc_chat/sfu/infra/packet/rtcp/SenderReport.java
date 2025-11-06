package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

public class SenderReport {
    private final int sender;
    private final int timestampMSW;
    private final int timestampLSW;
    private final int rtpTimestamp;
    private final int senderPacketCount;
    private final int senderOctetCount;

    private final byte[] message;

    public static class Builder {
        private int sender;
        private int timestampMSW;
        private int timestampLSW;
        private int rtpTimestamp;
        private int senderPacketCount;
        private int senderOctetCount;

        public Builder sender(int sender) {
            this.sender = sender;
            return this;
        }

        public Builder timestampMSW(int timestampMSW) {
            this.timestampMSW = timestampMSW;
            return this;
        }

        public Builder timestampLSW(int timestampLSW) {
            this.timestampLSW = timestampLSW;
            return this;
        }

        public Builder rtpTimestamp(int rtpTimestamp) {
            this.rtpTimestamp = rtpTimestamp;
            return this;
        }

        public Builder senderPacketCount(int senderPacketCount) {
            this.senderPacketCount = senderPacketCount;
            return this;
        }

        public Builder senderOctetCount(int senderOctetCount) {
            this.senderOctetCount = senderOctetCount;
            return this;
        }

        public SenderReport build() {
            return new SenderReport(this);
        }
    }

    private SenderReport(Builder builder) {
        sender = builder.sender;
        timestampMSW = builder.timestampMSW;
        timestampLSW = builder.timestampLSW;
        rtpTimestamp = builder.rtpTimestamp;
        senderPacketCount = builder.senderPacketCount;
        senderOctetCount = builder.senderOctetCount;
        message = createMessage();
    }

    private byte[] createMessage() {
        ByteBuilder bb = new ByteBuilder(28);
        bb.setInt(0, 2, 2);
        bb.setInt(2, 3, 0);
        bb.setInt(3, 8, 0);
        bb.setInt(8, 16, 200);
        bb.setInt(16, 32, 6);
        bb.setInt(32, 64, sender);
        bb.setInt(64, 96, timestampMSW);
        bb.setInt(96, 128, timestampLSW);
        bb.setInt(128, 160, rtpTimestamp);
        bb.setInt(160, 192, senderPacketCount);
        bb.setInt(192, 224, senderOctetCount);
        return bb.get();
    }

    public byte[] getMessage() {
        return this.message;
    }
}
