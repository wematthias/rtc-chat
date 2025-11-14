package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.NackPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.PliPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PliParserTest {

    @Test
    public void testPliParser() {
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] message = pliPacket.getMessage();

        PliParser parser = new PliParser();
        PliPacket pli = parser.parse(message, 0);

        assertEquals(mediaSource, pli.getMediaSource());
        assertEquals(packetSender, pli.getPacketSender());
    }

    @Test
    public void testCannotParse() {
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

        PliParser parser = new PliParser();
        assertFalse(parser.canParse(nackMessage, 0));
    }

    @Test
    public void testCanParse() {
        int pliSource = 123;
        int pliSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(pliSource)
                .packetSender(pliSender)
                .build();
        byte[] pliMessage = pliPacket.getMessage();

        PliParser parser = new PliParser();
        assertTrue(parser.canParse(pliMessage, 0));
    }
}
