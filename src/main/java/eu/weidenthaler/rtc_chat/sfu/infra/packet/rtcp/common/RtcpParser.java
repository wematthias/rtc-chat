package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common;

public interface RtcpParser {

    boolean canParse(byte[] message, int offset);

    RtcpPacket parse(byte[] message, int offset);
}
