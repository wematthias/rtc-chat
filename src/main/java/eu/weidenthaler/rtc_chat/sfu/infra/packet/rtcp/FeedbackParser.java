package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

public interface FeedbackParser {
    boolean canParse(byte[] message, int offset);

    FeedbackMessage parse(byte[] message, int offset);
}
