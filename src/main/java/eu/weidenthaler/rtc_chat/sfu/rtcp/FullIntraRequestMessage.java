package eu.weidenthaler.rtc_chat.sfu.rtcp;

/*
*  RFC 5104
*/
public class FullIntraRequestMessage extends FeedbackMessage {
    private FullIntraRequestMessage(long senderSsrc, long mediaSsrc, byte[] fci) {
        super(
                2,
                4,
                206,
                senderSsrc,
                mediaSsrc,
                fci
        );
    }

    public static FullIntraRequestMessage createFullIntraRequestMessage(long senderSsrc, long mediaSsrc, long[] requestedSenders) {
        byte[] fci = new byte[2 * requestedSenders.length * 4];
        int sequenceNumber = 0; // arbitrary init value, increases by one, mod 256
        for (int i = 0; i < requestedSenders.length; i++) {
            int ssrc = (int) requestedSenders[i];
            fci[i * 8] = (byte) ((ssrc >> 24) & 0xff);
            fci[i * 8 + 1] = (byte) ((ssrc >> 16) & 0xff);
            fci[i * 8 + 2] = (byte) ((ssrc >> 8) & 0xff);
            fci[i * 8 + 3] = (byte) (ssrc & 0xff);
            fci[i * 8 + 4] = (byte) ((sequenceNumber % 256) & 0xff);
            sequenceNumber++;
        }
        return new FullIntraRequestMessage(senderSsrc, mediaSsrc, fci);
    }
}
