package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.FeedbackMessage;

public interface FeedbackParser extends RtcpParser {
    @Override
    boolean canParse(byte[] message, int offset);

    @Override
    FeedbackMessage parse(byte[] message, int offset);
}
