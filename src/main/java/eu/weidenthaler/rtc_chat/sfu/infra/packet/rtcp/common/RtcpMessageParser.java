package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common;

import java.util.List;

public class RtcpMessageParser {

    private final List<RtcpParser> parsers;

    public RtcpMessageParser(List<RtcpParser> parsers) {
        this.parsers = parsers;
    }

    public RtcpPacket parse(byte[] message, int offset) {
        return parsers.stream()
                .filter(p -> p.canParse(message, offset))
                .findFirst()
                .map(p -> p.parse(message, offset))
                .orElseThrow(() -> new IllegalArgumentException("Unknown RTCP type"));
    }

    public boolean canParse(byte[] message, int offset) {
        return parsers.stream().anyMatch(parser -> parser.canParse(message, offset));
    }
}
