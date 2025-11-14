package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback;

public final class FeedbackMessageUtil {

    private FeedbackMessageUtil() {}

    public static int packetSender(byte[] message, int offset) {
        return (message[offset + 4] & 0xff) << 24 | (message[offset + 5] & 0xff) << 16 | (message[offset + 6] & 0xff) << 8 | (message[offset + 7] & 0xff);
    }

    public static int mediaSource(byte[] message, int offset) {
        return (message[offset + 8] & 0xff) << 24 | (message[offset + 9] & 0xff) << 16 | (message[offset + 10] & 0xff) << 8 | (message[offset + 11] & 0xff);
    }
}
