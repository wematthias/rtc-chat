package eu.weidenthaler.rtc_chat.sfu.rtcp;

public class PictureLossIndicationMessage extends FeedbackMessage {
    public PictureLossIndicationMessage(long senderSsrc, long mediaSsrc) {
        super(
                2,
                1,
                206,
                senderSsrc,
                mediaSsrc,
                new byte[0]
        );
    }
}
