package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.NackPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.PliPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.PliParser;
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
        ParseResult<PliPacket> result = parser.parse(message, 0);
        PliPacket pli = result.packet();

        assertEquals(mediaSource, pli.getMediaSource());
        assertEquals(packetSender, pli.getPacketSender());
        assertEquals(12, result.nextOffset());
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
