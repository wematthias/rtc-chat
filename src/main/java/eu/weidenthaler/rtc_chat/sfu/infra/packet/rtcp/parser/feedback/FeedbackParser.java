package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.FeedbackMessage;

public interface FeedbackParser<T extends FeedbackMessage> extends RtcpParser {
    @Override
    boolean canParse(byte[] message, int offset);

    @Override
    ParseResult<T> parse(byte[] message, int offset);
}
