package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

public class PliParser implements FeedbackParser {
    @Override
    public PliPacket parse(byte[] message, int offset) {
        int packetSender = FeedbackMessageUtil.packetSender(message, offset);
        int mediaSource = FeedbackMessageUtil.mediaSource(message, offset);
        return new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        int fmt = message[offset] & 0x1f;
        int pt = message[offset + 1] & 0xff;
        return fmt == PliPacket.FMT && pt == PliPacket.PT;
    }
}
