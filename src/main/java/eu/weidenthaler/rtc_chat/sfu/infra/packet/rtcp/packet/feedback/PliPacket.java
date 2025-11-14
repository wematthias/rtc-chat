package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback;

import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

public class PliPacket extends FeedbackMessage {
    private static final int PADDING = 0;
    public static final int FMT = 1;
    public static final int PT = 206;
    private static final int LENGTH = 2;

    public static class Builder extends FeedbackMessage.Builder<Builder> {
        @Override
        public PliPacket build() {
            return new PliPacket(this);
        }

        @Override
        protected PliPacket.Builder self() {
            return this;
        }
    }

    private PliPacket(Builder builder) {
        super(builder);
    }

    @Override
    public byte[] getMessage() {
        ByteBuilder bb = new ByteBuilder(12);
        bb.setInt(0, 2, VERSION);
        bb.setInt(2, 3, PADDING);
        bb.setInt(3, 8, FMT);
        bb.setInt(8, 16, PT);
        bb.setInt(16, 32, LENGTH);
        bb.setInt(32, 64, packetSender);
        bb.setInt(64, 96, mediaSource);
        return bb.get();
    }
}
