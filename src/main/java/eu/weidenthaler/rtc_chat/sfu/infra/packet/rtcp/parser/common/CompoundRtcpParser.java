package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpPacket;

import java.util.ArrayList;
import java.util.List;

public class CompoundRtcpParser {

    private RtcpParserDispatcher dispatcher;

    public CompoundRtcpParser(RtcpParserDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    public List<RtcpPacket> parse(byte[] message, int offset) {
        int position = offset;
        List<RtcpPacket> packetList = new ArrayList<>();
        while (position < message.length) {
            ParseResult<RtcpPacket> packet = dispatcher.parse(message, position);
            packetList.add(packet.packet());
            position += packet.nextOffset();
        }
        return packetList;
    }

    public boolean canParse(byte[] message, int offset) {
        return dispatcher.canParse(message, offset);
    }
}
