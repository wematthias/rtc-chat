package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpPacket;

import java.util.List;

public class RtcpParserDispatcher implements RtcpParser<RtcpPacket> {

    private final List<RtcpParser<? extends RtcpPacket>> parsers;

    public RtcpParserDispatcher(List<RtcpParser<? extends RtcpPacket>> parsers) {
        this.parsers = parsers;
    }

    public ParseResult<RtcpPacket> parse(byte[] message, int offset) {
        ParseResult<? extends RtcpPacket> result = parsers.stream()
                .filter(p -> p.canParse(message, offset))
                .findFirst()
                .map(p -> p.parse(message, offset))
                .orElseThrow(() -> new IllegalArgumentException("Unknown RTCP type"));
        return new ParseResult<>(result.packet(), result.nextOffset());
    }

    public boolean canParse(byte[] message, int offset) {
        return parsers.stream().anyMatch(parser -> parser.canParse(message, offset));
    }
}
