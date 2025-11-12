package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import java.util.List;
import java.util.Optional;

public class FeedbackMessageParser implements FeedbackParser {

    private final List<FeedbackParser> parsers;

    public FeedbackMessageParser(List<FeedbackParser> parsers) {
        this.parsers = parsers;
    }

    @Override
    public FeedbackMessage parse(byte[] message, int offset) {
        Optional<FeedbackParser> parser = parsers.stream().filter(p -> p.canParse(message, offset)).findFirst();
        if (parser.isEmpty()) throw new IllegalArgumentException("Couldn't find suitable parser for the message.");
        return parser.get().parse(message, offset);
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        return parsers.stream().anyMatch(parser -> parser.canParse(message, offset));
    }
}
