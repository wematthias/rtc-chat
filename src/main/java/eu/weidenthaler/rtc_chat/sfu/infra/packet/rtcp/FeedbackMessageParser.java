package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

public abstract class FeedbackMessageParser {

    public static FeedbackMessage parse(byte[] message, int offset) {
        int fmt = message[offset] & 0x1f;
        int pt = message[offset + 1] & 0xff;

        if (fmt == 1 && pt == 205) {
            return NackParser.parse(message, offset);
        } else if (fmt == 1 && pt == 206) {
            return PliParser.parse(message, offset);
        }
        throw new IllegalArgumentException("Unknown feedback message type");
    }

    public static int packetSender(byte[] message, int offset) {
        return (message[offset + 4] & 0xff) << 24 | (message[offset + 5] & 0xff) << 16 | (message[offset + 6] & 0xff) << 8 | (message[offset + 7] & 0xff);
    }

    public static int mediaSource(byte[] message, int offset) {
        return (message[offset + 8] & 0xff) << 24 | (message[offset + 9] & 0xff) << 16 | (message[offset + 10] & 0xff) << 8 | (message[offset + 11] & 0xff);
    }
}
