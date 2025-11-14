package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.common.RtcpPacket;

public interface RtcpParser<T extends RtcpPacket> {

    boolean canParse(byte[] message, int offset);

    ParseResult<T> parse(byte[] message, int offset);
}
