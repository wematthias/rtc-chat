package eu.weidenthaler.rtc_chat.sfu.rtcp;

public class NackMessage extends FeedbackMessage {
    private NackMessage(long senderSsrc, long mediaSsrc, byte[] fci) {
        super(
                2,
                1,
                205,
                senderSsrc,
                mediaSsrc,
                fci
        );
    }

    public static NackMessage createNackMessage(long senderSsrc, long mediaSsrc, int[] packetId, short[] bitmapFollowingLostPackages) {
        if (packetId.length == 0 || packetId.length != bitmapFollowingLostPackages.length) {
            throw new IllegalArgumentException("pid does not match blp (bitmap) length while sending NACK message.");
        }
        byte[] fci = new byte[packetId.length * 4];
        for (int i = 0; i < fci.length / 4; i++) {
            fci[4 * i] = (byte) ((packetId[i] >> 8) & 0xff);
            fci[4 * i + 1] = (byte) (packetId[i] & 0xff);
            fci[4 * i + 2] = (byte) ((bitmapFollowingLostPackages[i] >> 8) & 0xff);
            fci[4 * i + 3] = (byte) (bitmapFollowingLostPackages[i] & 0xff);
        }
        return new NackMessage(
                senderSsrc,
                mediaSsrc,
                fci
        );
    }
}
