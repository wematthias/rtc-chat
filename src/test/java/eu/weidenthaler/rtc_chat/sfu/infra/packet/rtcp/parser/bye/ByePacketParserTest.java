package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.bye;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.bye.ByePacket;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ByePacketParserTest {

    @Test
    public void testByePacketContent() {
        List<Integer> ssrc = List.of(234, -123);
        String reason = "Pfia di!";
        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .reason(reason)
                .build();
        byte[] message = byePacket.getMessage();

        ByePacketParser parser = new ByePacketParser();
        ByePacket packet = parser.parse(message, 0);

        assertEquals(ssrc, packet.getSsrc());
        assertEquals(reason, packet.getReason());
    }

    @Test
    public void testByePacketContentNoReason() {
        List<Integer> ssrc = List.of(234, -123);
        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .build();
        byte[] message = byePacket.getMessage();

        ByePacketParser parser = new ByePacketParser();
        ByePacket packet = parser.parse(message, 0);

        assertEquals(ssrc, packet.getSsrc());
        assertNull(packet.getReason());
    }

    @Test
    public void testByePacketCanParse() {
        List<Integer> ssrc = List.of(234, -123);
        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .build();
        byte[] message = byePacket.getMessage();

        ByePacketParser parser = new ByePacketParser();

        assertTrue(parser.canParse(message, 0));
        assertFalse(parser.canParse(message, 1));
    }
}
