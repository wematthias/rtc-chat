package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesChunk;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesItem;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SdesPacketTest {

    @Test
    public void testSdesContent() {
        int ssrc = 123;
        String cname = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.CNAME)
                .value(cname)
                .build();
        SdesChunk chunk = new SdesChunk.Builder()
                .ssrc(ssrc)
                .item(List.of(item))
                .build();
        SdesPacket sdesPacket = new SdesPacket.Builder()
                .chunk(List.of(chunk))
                .build();

        byte[] message = sdesPacket.getMessage();
        int version = (message[0] & 0xff) >> 6;
        int padding = (message[0] & 0b0010_0000) >> 5;
        int sourceCount = (message[0] & 0b0001_1111);
        int pt = (message[1] & 0xff);
        int length = ((message[2] & 0xff) << 8) | (message[3] & 0xff);
        assertEquals(2, version);
        assertEquals(0, padding);
        assertEquals(1, sourceCount);
        assertEquals(202, pt);
        assertEquals(message.length / 4 - 1, length);
    }
}
