package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpPacket;

public abstract class FeedbackMessage extends RtcpPacket {
    static final int VERSION = 2;
    final int mediaSource;
    final int packetSender;

    abstract static class Builder<T extends Builder<T>> {
        int mediaSource;
        int packetSender;

        public T mediaSource(int mediaSource) {
            this.mediaSource = mediaSource;
            return self();
        }

        public T packetSender(int packetSender) {
            this.packetSender = packetSender;
            return self();
        }

        abstract FeedbackMessage build();

        abstract T self();
    }

    FeedbackMessage(Builder<?> builder) {
        this.mediaSource = builder.mediaSource;
        this.packetSender = builder.packetSender;
    }

    public int getMediaSource() {
        return mediaSource;
    }

    public int getPacketSender() {
        return packetSender;
    }

    public abstract byte[] getMessage();
}
