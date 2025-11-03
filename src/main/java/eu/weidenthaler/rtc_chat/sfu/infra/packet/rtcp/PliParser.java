package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

public class PliParser extends FeedbackMessageParser {
    public static PliPacket parse(byte[] message, int offset) {
        int packetSender = packetSender(message, offset);
        int mediaSource = mediaSource(message, offset);
        return new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
    }
}
