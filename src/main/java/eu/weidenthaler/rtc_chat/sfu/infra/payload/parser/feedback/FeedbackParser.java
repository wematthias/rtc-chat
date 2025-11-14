package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.FeedbackMessage;

public interface FeedbackParser<T extends FeedbackMessage> extends RtcpParser {
    @Override
    boolean canParse(byte[] message, int offset);

    @Override
    ParseResult<T> parse(byte[] message, int offset);
}
