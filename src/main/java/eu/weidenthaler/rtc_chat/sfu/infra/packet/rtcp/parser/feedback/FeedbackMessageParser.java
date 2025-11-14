package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.FeedbackMessage;

import java.util.List;
import java.util.Optional;

public class FeedbackMessageParser implements RtcpParser<FeedbackMessage> {

    private final List<FeedbackParser<? extends FeedbackMessage>> parsers;

    public FeedbackMessageParser(List<FeedbackParser<? extends FeedbackMessage>> parsers) {
        this.parsers = parsers;
    }

    @Override
    public ParseResult<FeedbackMessage> parse(byte[] message, int offset) {
        Optional<FeedbackParser<? extends FeedbackMessage>> parser = parsers.stream().filter(p -> p.canParse(message, offset)).findFirst();
        if (parser.isEmpty()) throw new IllegalArgumentException("Couldn't find suitable parser for the message.");
        ParseResult<? extends FeedbackMessage> result = parser.get().parse(message, offset);
        return new ParseResult<>(result.packet(), result.nextOffset());
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        return parsers.stream().anyMatch(parser -> parser.canParse(message, offset));
    }
}
