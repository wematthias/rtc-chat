package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

import java.util.List;

public class NackPacket {

    private static final int VERSION = 2;
    private static final int PADDING = 0;
    private static final int FMT = 1;
    private static final int PT = 205;

    private final int mediaSource;
    private final int packetSender;
    private final List<Integer> packetId;
    private final List<Integer> bitmapLostPackets;
    private final byte[] message;

    public static class Builder {
        private int mediaSource;
        private int packetSender;
        private List<Integer> packetId;
        private List<Integer> bitmapLostPackets;

        public Builder mediaSource(int mediaSource) {
            this.mediaSource = mediaSource;
            return this;
        }

        public Builder packetSender(int packetSender) {
            this.packetSender = packetSender;
            return this;
        }

        public Builder packetId(int packetId) {
            this.packetId = List.of(packetId);
            return this;
        }

        public Builder packetId(List<Integer> packetId) {
            this.packetId = packetId;
            return this;
        }

        public Builder bitmapLostPackets(int bitmapLostPackets) {
            this.bitmapLostPackets = List.of(bitmapLostPackets);
            return this;
        }

        public Builder bitmapLostPackets(List<Integer> bitmapLostPackets) {
            this.bitmapLostPackets = bitmapLostPackets;
            return this;
        }

        public NackPacket build() {
            return new NackPacket(this);
        }
    }

    private NackPacket(Builder builder) {
        this.mediaSource = builder.mediaSource;
        this.packetSender = builder.packetSender;
        this.packetId = builder.packetId;
        this.bitmapLostPackets = builder.bitmapLostPackets;
        this.message = constructMessage();
    }

    private byte[] constructMessage() {
        ByteBuilder bb = new ByteBuilder(12 + 4 * packetId.size());
        bb.setInt(0, 2, VERSION);
        bb.setInt(2, 3, PADDING);
        bb.setInt(3, 8, FMT);
        bb.setInt(8, 16, PT);
        int length = 2 + packetId.size();
        bb.setInt(16, 32, length);
        bb.setInt(32, 64, packetSender);
        bb.setInt(64, 96, mediaSource);
        for (int i = 0; i < packetId.size(); i++) {
            bb.setInt(96 + i * 32, 112 + i * 32, packetId.get(i));
        }
        for (int i = 0; i < Math.min(bitmapLostPackets.size(), packetId.size()); i++) {
            bb.setInt(112 + i * 32, 128 + i * 32, bitmapLostPackets.get(i));
        }
        return bb.get();
    }

    public byte[] getMessage() {
        return this.message;
    }
}
