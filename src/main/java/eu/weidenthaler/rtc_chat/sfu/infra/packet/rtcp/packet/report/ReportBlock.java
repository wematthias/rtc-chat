package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report;

import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

public class ReportBlock {
    private final int ssrc;
    private final int fractionLost;
    private final int packetsLost;
    private final int highestSequence;
    private final int jitter;
    private final int lastSenderReportTimestamp;
    private final int delay;
    private final static int PACKET_LOST_BIT_LIMIT = 8388608;

    public static class Builder {
        private int ssrc;
        private int fractionLost;
        private int packetsLost;
        private int highestSequence;
        private int jitter;
        private int lastSenderReportTimestamp;
        private int delay;

        public Builder ssrc(int ssrc) {
            this.ssrc = ssrc;
            return this;
        }

        public Builder fractionLost(int fractionLost) {
            this.fractionLost = fractionLost;
            return this;
        }

        public Builder packetsLost(int packetsLost) {
            this.packetsLost = packetsLost;
            return this;
        }

        public Builder highestSequence(int highestSequence) {
            this.highestSequence = highestSequence;
            return this;
        }

        public Builder jitter(int jitter) {
            this.jitter = jitter;
            return this;
        }

        public Builder lastSenderReportTimestamp(int lastSenderReportTimestamp) {
            this.lastSenderReportTimestamp = lastSenderReportTimestamp;
            return this;
        }

        public Builder delay(int delay) {
            this.delay = delay;
            return this;
        }

        public ReportBlock build() {
            return new ReportBlock(this);
        }
    }

    private ReportBlock(Builder builder) {
        ssrc = builder.ssrc;
        fractionLost = builder.fractionLost;
        packetsLost = builder.packetsLost;
        highestSequence = builder.highestSequence;
        jitter = builder.jitter;
        lastSenderReportTimestamp = builder.lastSenderReportTimestamp;
        delay = builder.delay;
    }

    public byte[] getMessage() {
        ByteBuilder bb = new ByteBuilder(24);
        bb.setInt(0, 32, ssrc);
        // RTC 3550: If the loss is negative due to duplicates, the fraction lost is set to zero.
        bb.setInt(32, 40, packetsLost < 0 ? 0 : fractionLost);
        int trimmedPacketsLost = Math.min(packetsLost, PACKET_LOST_BIT_LIMIT - 1);
        trimmedPacketsLost = Math.max(trimmedPacketsLost, -PACKET_LOST_BIT_LIMIT);
        bb.setSignedInt(40, 64, trimmedPacketsLost);
        bb.setInt(64, 96, highestSequence);
        bb.setInt(96, 128, jitter);
        bb.setInt(128, 160, lastSenderReportTimestamp);
        bb.setInt(160, 192, delay);
        return bb.get();
    }

    public int getSsrc() {
        return ssrc;
    }

    public int getFractionLost() {
        return fractionLost;
    }

    public int getPacketsLost() {
        return packetsLost;
    }

    public int getHighestSequence() {
        return highestSequence;
    }

    public int getJitter() {
        return jitter;
    }

    public int getLastSenderReportTimestamp() {
        return lastSenderReportTimestamp;
    }

    public int getDelay() {
        return delay;
    }
}
