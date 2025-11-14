package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.bye;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.bye.ByePacket;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ByePacketTest {

    @Test
    public void testByeContent() {
        int ssrc = 234;
        String reason = "Pfia di!";

        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(List.of(ssrc))
                .reason(reason)
                .build();
        byte[] message = byePacket.getMessage();

        int version = (message[0] & 0xff) >> 6;
        int pt = message[1] & 0xff;
        int sourceCount = message[0] & 0b0001_1111;
        int messageSsrc = ((message[4] & 0xff) << 24) | ((message[5] & 0xff) << 16) | ((message[6] & 0xff) << 8) | (message[7] & 0xff);
        int reasonLength = message[8] & 0xff;
        byte[] messageReasonBytes = Arrays.copyOfRange(message, 9, 9 + reasonLength);
        String messageReason = new String(messageReasonBytes, StandardCharsets.UTF_8);
        assertEquals(2, version);
        assertEquals(203, pt);
        assertEquals(1, sourceCount);
        assertEquals(ssrc, messageSsrc);
        assertEquals(reason, messageReason);
    }

    @Test
    public void testByeContentReasonNoPadding() {
        int ssrc = 234;
        String reason = "Servus ";

        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(List.of(ssrc))
                .reason(reason)
                .build();
        byte[] message = byePacket.getMessage();

        int version = (message[0] & 0xff) >> 6;
        int pt = message[1] & 0xff;
        int sourceCount = message[0] & 0b0001_1111;
        int messageSsrc = ((message[4] & 0xff) << 24) | ((message[5] & 0xff) << 16) | ((message[6] & 0xff) << 8) | (message[7] & 0xff);
        int reasonLength = message[8] & 0xff;
        byte[] messageReasonBytes = Arrays.copyOfRange(message, 9, 9 + reasonLength);
        String messageReason = new String(messageReasonBytes, StandardCharsets.UTF_8);
        assertEquals(2, version);
        assertEquals(203, pt);
        assertEquals(1, sourceCount);
        assertEquals(ssrc, messageSsrc);
        assertEquals(reason, messageReason);
    }

    @Test
    public void testByeContentMultipleSsrc() {
        List<Integer> ssrc = List.of(234, -123);

        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .build();
        byte[] message = byePacket.getMessage();

        int sourceCount = message[0] & 0b0001_1111;
        int messageSsrc1 = ((message[4] & 0xff) << 24) | ((message[5] & 0xff) << 16) | ((message[6] & 0xff) << 8) | (message[7] & 0xff);
        int messageSsrc2 = ((message[8] & 0xff) << 24) | ((message[9] & 0xff) << 16) | ((message[10] & 0xff) << 8) | (message[11] & 0xff);
        assertEquals(ssrc.size(), sourceCount);
        assertEquals(ssrc.get(0), messageSsrc1);
        assertEquals(ssrc.get(1), messageSsrc2);
    }

    @Test
    public void testByeTooLongReasonContent() {
        int ssrc = 234;
        String reason = "||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||" +
                "||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||" +
                "||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||||";

        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(List.of(ssrc))
                .reason(reason)
                .build();
        assertThrows(IllegalArgumentException.class, byePacket::getMessage);
    }
}
