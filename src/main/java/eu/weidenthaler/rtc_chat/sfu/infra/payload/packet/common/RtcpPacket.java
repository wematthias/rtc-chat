package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.common;

public abstract class RtcpPacket {

    protected static final int VERSION = 2;

    public abstract byte[] getMessage();
}
