package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesChunk;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesItem;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SdesChunkTest {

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

        byte[] message = chunk.getMessage();

        int messageSsrc = ((message[0] & 0xff) << 24) | ((message[1] & 0xff) << 16) | ((message[2] & 0xff) << 8) | (message[3] & 0xff);
        int type = message[4] & 0xff;
        int length = message[5] & 0xff;
        int padding = ((message[10] & 0xff) << 8) | (message[11] & 0xff);

        assertEquals(ssrc, messageSsrc);
        assertEquals(1, type);
        assertEquals(4, length);
        assertEquals(0, padding);
    }

    @Test
    public void testNoPaddingSdesContent() {
        int ssrc = 123;
        String cname = "Hias ";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.CNAME)
                .value(cname)
                .build();
        SdesChunk chunk = new SdesChunk.Builder()
                .ssrc(ssrc)
                .item(List.of(item))
                .build();

        byte[] message = chunk.getMessage();

        int messageSsrc = ((message[0] & 0xff) << 24) | ((message[1] & 0xff) << 16) | ((message[2] & 0xff) << 8) | (message[3] & 0xff);
        int type = message[4] & 0xff;
        int length = message[5] & 0xff;
        int padding = (message[11] & 0xff);

        assertEquals(ssrc, messageSsrc);
        assertEquals(1, type);
        assertEquals(5, length);
        assertEquals(0, padding);
    }

    @Test
    public void testMultipleSdesItemsContent() {
        int ssrc = 123;
        String cname = "Hias";
        SdesItem item = new SdesItem.Builder()
                .type(SdesType.CNAME)
                .value(cname)
                .build();

        String cname2 = "Hias ";
        SdesItem item2 = new SdesItem.Builder()
                .type(SdesType.CNAME)
                .value(cname2)
                .build();
        SdesChunk chunk = new SdesChunk.Builder()
                .ssrc(ssrc)
                .item(List.of(item, item2))
                .build();

        byte[] message = chunk.getMessage();

        int messageSsrc = ((message[0] & 0xff) << 24) | ((message[1] & 0xff) << 16) | ((message[2] & 0xff) << 8) | (message[3] & 0xff);
        int type = message[4] & 0xff;
        int length = message[5] & 0xff;
        int type2 = message[10] & 0xff;
        int length2 = message[11] & 0xff;
        int padding = (message[17] & 0xff) << 16 | ((message[18] & 0xff) << 8) | (message[19] & 0xff);

        assertEquals(ssrc, messageSsrc);
        assertEquals(1, type);
        assertEquals(4, length);
        assertEquals(1, type2);
        assertEquals(5, length2);
        assertEquals(0, padding);
    }
}
