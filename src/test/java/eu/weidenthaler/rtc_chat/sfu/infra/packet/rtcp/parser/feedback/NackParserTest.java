package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.NackPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.PliPacket;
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

        NackParser parser = new NackParser();
        NackPacket nack = parser.parse(packet, 0);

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

        NackParser parser = new NackParser();
        NackPacket nack = parser.parse(packet, 0);

        assertEquals(packetId, nack.getPacketId());
        assertEquals(bitmapLostPackets, nack.getBitmapLostPackets());
        assertEquals(mediaSource, nack.getMediaSource());
        assertEquals(packetSender, nack.getPacketSender());
    }

    @Test
    public void testCanParse() {
        int nackSource = -123;
        int nackSender = -234;
        int packetId = 42;
        int bitmapLostPackets = 0x5;
        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(nackSource)
                .packetSender(nackSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets).build();
        byte[] nackMessage = nackPacket.getMessage();

        NackParser parser = new NackParser();
        assertTrue(parser.canParse(nackMessage, 0));
    }

    @Test
    public void testCannotParse() {
        int pliSource = 123;
        int pliSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(pliSource)
                .packetSender(pliSender)
                .build();
        byte[] pliMessage = pliPacket.getMessage();

        NackParser parser = new NackParser();
        assertFalse(parser.canParse(pliMessage, 0));
    }
}
