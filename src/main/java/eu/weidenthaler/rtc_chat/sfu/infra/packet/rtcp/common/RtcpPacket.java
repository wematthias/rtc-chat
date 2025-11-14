package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common;

public abstract class RtcpPacket {

    protected static final int VERSION = 2;

    public abstract byte[] getMessage();
}
