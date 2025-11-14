package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpPacket;

public interface RtcpParser<T extends RtcpPacket> {

    boolean canParse(byte[] message, int offset);

    ParseResult<T> parse(byte[] message, int offset);
}
