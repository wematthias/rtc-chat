package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes.SdesChunk;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes.SdesPacket;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SdesPacketParserTest {

    @Test
    public void testSdesPacketContent() {
        int ssrc = 123;
        SdesChunk chunk = new SdesChunk.Builder()
                .ssrc(ssrc)
                .build();
        int ssrc2 = 124;
        SdesChunk chunk2 = new SdesChunk.Builder()
                .ssrc(ssrc2)
                .build();
        SdesPacket sdesPacket = new SdesPacket.Builder()
                .chunk(List.of(chunk, chunk2))
                .build();
        byte[] message = sdesPacket.getMessage();

        SdesPacketParser parser = new SdesPacketParser();
        SdesPacket packet = parser.parse(message, 0);

        assertEquals(2, packet.getChunk().size());
        assertEquals(ssrc, packet.getChunk().get(0).getSsrc());
        assertEquals(ssrc2, packet.getChunk().get(1).getSsrc());
    }

    @Test
    public void testEmptySdesPacketContent() {
        SdesPacket sdesPacket = new SdesPacket.Builder()
                .build();
        byte[] message = sdesPacket.getMessage();

        SdesPacketParser parser = new SdesPacketParser();
        SdesPacket packet = parser.parse(message, 0);

        assertEquals(0, packet.getChunk().size());
    }

    @Test
    public void testSdesPacketCanParse() {
        SdesPacket sdesPacket = new SdesPacket.Builder()
                .build();
        byte[] message = sdesPacket.getMessage();

        SdesPacketParser parser = new SdesPacketParser();

        assertTrue(parser.canParse(message, 0));
        assertFalse(parser.canParse(message, 1));
    }
}
