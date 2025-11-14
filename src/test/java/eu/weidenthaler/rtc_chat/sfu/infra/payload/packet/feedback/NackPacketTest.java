package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.NackPacket;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NackPacketTest {

    @Test
    public void testCreateNackPacket() {
        int mediaSource = 123;
        int packetSender = 234;
        int packetId = 42;
        int bitmapLostPackets = 0x5;

        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets).build();
    }

    @Test
    public void testNackHeaderContent() {
        int mediaSource = -123;
        int packetSender = -234;
        int packetId = 42;
        int bitmapLostPackets = 0x5;

        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets).build();

        byte[] message = nackPacket.getMessage();
        int version = (message[0] & 0xff) >> 6;
        assertEquals(2, version);

        int padding = (message[0] & 0x20);
        assertEquals(0, padding);

        int fmt = (message[0] & 0x1f);
        assertEquals(1, fmt);

        int pt = (message[1] & 0xff);
        assertEquals(205, pt);

        int length = ((message[2] & 0xff) << 8) | ((message[3] & 0xff));
        assertEquals(3, length);

        int sender = ((message[4] & 0xff) << 24) | ((message[5] & 0xff) << 16) | ((message[6] & 0xff) << 8) | (message[7] & 0xff);
        assertEquals(packetSender, sender);

        int source = ((message[8] & 0xff) << 24) | ((message[9] & 0xff) << 16) | ((message[10] & 0xff) << 8) | (message[11] & 0xff);
        assertEquals(mediaSource, source);
    }

    @Test
    public void testNackContent() {
        int mediaSource = -123;
        int packetSender = -234;
        int packetId = 42;
        int bitmapLostPackets = 0x5;

        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets).build();

        byte[] message = nackPacket.getMessage();

        int pid = ((message[12] & 0xff) << 8) | ((message[13] & 0xff));
        assertEquals(packetId, pid);

        int blp = ((message[14] & 0xff) << 8) | ((message[15] & 0xff));
        assertEquals(bitmapLostPackets, blp);
    }

    @Test
    public void testMultiplePacketNackContent() {
        int mediaSource = -123;
        int packetSender = -234;
        List<Integer> packetId = List.of(42, 111);
        List<Integer> bitmapLostPackets = List.of(0x5, 0xa1);

        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets).build();

        byte[] message = nackPacket.getMessage();

        int length = ((message[2] & 0xff) << 8) | ((message[3] & 0xff));
        assertEquals(4, length);

        int pid = ((message[12] & 0xff) << 8) | ((message[13] & 0xff));
        assertEquals(packetId.get(0), pid);

        int blp = ((message[14] & 0xff) << 8) | ((message[15] & 0xff));
        assertEquals(bitmapLostPackets.get(0), blp);

        int pid2 = ((message[16] & 0xff) << 8) | ((message[17] & 0xff));
        assertEquals(packetId.get(1), pid2);

        int blp2 = ((message[18] & 0xff) << 8) | ((message[19] & 0xff));
        assertEquals(bitmapLostPackets.get(1), blp2);
    }
}
