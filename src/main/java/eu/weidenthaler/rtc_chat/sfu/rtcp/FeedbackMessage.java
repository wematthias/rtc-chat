package eu.weidenthaler.rtc_chat.sfu.rtcp;

import java.nio.ByteBuffer;

/*
*   Common feedback message format (RTC 4585):
*   0                   1                   2                   3
*   0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1
*   +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
*   |V=2|P|   FMT   |       PT      |          length               |
*   +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
*   |                  SSRC of packet sender                        |
*   +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
*   |                  SSRC of media source                         |
*   +-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
*   :            Feedback Control Information (FCI)                 :
*   :                                                               :
*
 */
public abstract class FeedbackMessage {

    private final int version;
    private final int fmt;
    private final int pt;
    private final long senderSsrc;
    private final long mediaSsrc;
    private final byte[] fci;

    FeedbackMessage(int version, int fmt, int pt, long senderSsrc, long mediaSsrc, byte[] fci) {
        this.version = version;
        this.fmt = fmt;
        this.pt = pt;
        this.senderSsrc = senderSsrc;
        this.mediaSsrc = mediaSsrc;
        this.fci = fci;
    }

    public byte[] getMessage() {
        // ByteBuffer is big endian by default
        byte[] bytes = new byte[3 * 4 + fci.length + ((fci.length % 4 == 0) ? 0 : (4 - (fci.length % 4)))];
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        byteBuffer.put( (byte) (
            version << 6
                | ((fci.length % 4) == 0 ? 0 : 1) << 5
                | fmt
            )
        );
        byteBuffer.put((byte) pt);
        byteBuffer.putShort((short) (2 + (fci.length / 4) + ((fci.length % 4 == 0) ? 0 : 1)));
        byteBuffer.putInt((int) senderSsrc);
        byteBuffer.putInt((int) mediaSsrc);
        byteBuffer.put(fci);
        return bytes;
    }
}
