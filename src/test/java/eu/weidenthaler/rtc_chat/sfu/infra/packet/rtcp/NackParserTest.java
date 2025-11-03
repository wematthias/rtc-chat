package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class NackParserTest {

    @Test
    public void testRtcpParserContent() {
        int mediaSource = -123;
        int packetSender = -234;
        int packetId = 42;
        int bitmapLostPackets = 0x5;
        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets).build();
        byte[] packet = nackPacket.getMessage();

        NackPacket nack = NackParser.parse(packet, 0);

        assertEquals(List.of(packetId), nack.getPacketId());
        assertEquals(List.of(bitmapLostPackets), nack.getBitmapLostPackets());
        assertEquals(mediaSource, nack.getMediaSource());
        assertEquals(packetSender, nack.getPacketSender());
    }

    @Test
    public void testRtcpParserMultipleNacks() {
        int mediaSource = -123;
        int packetSender = -234;
        List<Integer> packetId = List.of(42, 43);
        List<Integer> bitmapLostPackets = List.of(0x5, 0x16);
        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets).build();
        byte[] packet = nackPacket.getMessage();

        NackPacket nack = NackParser.parse(packet, 0);

        assertEquals(packetId, nack.getPacketId());
        assertEquals(bitmapLostPackets, nack.getBitmapLostPackets());
        assertEquals(mediaSource, nack.getMediaSource());
        assertEquals(packetSender, nack.getPacketSender());
    }
}
