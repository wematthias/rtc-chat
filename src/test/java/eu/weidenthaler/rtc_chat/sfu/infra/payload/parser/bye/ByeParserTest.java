package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.bye;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.bye.ByeParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.bye.ByePacket;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ByeParserTest {

    @Test
    public void testByePacketContent() {
        List<Integer> ssrc = List.of(234, -123);
        String reason = "Pfia di!";
        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .reason(reason)
                .build();
        byte[] message = byePacket.getMessage();

        ByeParser parser = new ByeParser();
        ParseResult<ByePacket> result = parser.parse(message, 0);
        ByePacket packet = result.packet();

        assertEquals(ssrc, packet.getSsrc());
        assertEquals(reason, packet.getReason());
        assertEquals(24, result.nextOffset());
    }

    @Test
    public void testByePacketContentNoReason() {
        List<Integer> ssrc = List.of(234, -123);
        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .build();
        byte[] message = byePacket.getMessage();

        ByeParser parser = new ByeParser();
        ByePacket packet = parser.parse(message, 0).packet();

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

        ByeParser parser = new ByeParser();

        assertTrue(parser.canParse(message, 0));
        assertFalse(parser.canParse(message, 1));
    }
}
