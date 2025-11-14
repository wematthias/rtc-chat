package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.PliPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PliPacketTest {

    @Test
    public void testCreatePliPacket() {
        int mediaSource = 123;
        int packetSender = 234;

        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
    }

    @Test
    public void testPliPacketContent() {
        int mediaSource = 123;
        int packetSender = 234;

        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] message = pliPacket.getMessage();

        int version = (message[0] & 0xff) >> 6;
        assertEquals(2, version);

        int padding = (message[0] & 0x20);
        assertEquals(0, padding);

        int fmt = (message[0] & 0x1f);
        assertEquals(1, fmt);

        int pt = (message[1] & 0xff);
        assertEquals(206, pt);

        int length = ((message[2] & 0xff) << 8) | ((message[3] & 0xff));
        assertEquals(2, length);

        int sender = ((message[4] & 0xff) << 24) | ((message[5] & 0xff) << 16) | ((message[6] & 0xff) << 8) | (message[7] & 0xff);
        assertEquals(packetSender, sender);

        int source = ((message[8] & 0xff) << 24) | ((message[9] & 0xff) << 16) | ((message[10] & 0xff) << 8) | (message[11] & 0xff);
        assertEquals(mediaSource, source);
    }
}
