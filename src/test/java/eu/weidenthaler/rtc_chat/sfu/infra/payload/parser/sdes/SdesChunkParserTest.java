package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesChunk;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesItem;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesType;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.sdes.SdesChunkParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class SdesChunkParserTest {

    @Test
    public void testChunkContent() {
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

        SdesChunkParser parser = new SdesChunkParser();
        ParseResult<SdesChunk> parsedResult = parser.parse(message, 0);
        SdesChunk parsedChunk = parsedResult.packet();

        assertEquals(ssrc, parsedChunk.getSsrc());
        assertEquals(1, parsedChunk.getItem().size());
        assertEquals(12, parsedResult.nextOffset());
    }

    @Test
    public void testMultipleItemChunkContent() {
        int ssrc = 123;
        String value = "Hias";
        SdesItem item = new SdesItem.Builder()
                .type(SdesType.CNAME)
                .value(value)
                .build();
        String value2 = "Hias2";
        SdesItem item2 = new SdesItem.Builder()
                .type(SdesType.NAME)
                .value(value2)
                .build();
        String value3 = "Hias3";
        String prefix = "Prefix";
        SdesItem item3 = new SdesItem.Builder()
                .type(SdesType.PRIV)
                .prefix(prefix)
                .value(value3)
                .build();
        SdesChunk chunk = new SdesChunk.Builder()
                .ssrc(ssrc)
                .item(List.of(item, item2, item3))
                .build();
        byte[] message = chunk.getMessage();

        SdesChunkParser parser = new SdesChunkParser();
        ParseResult<SdesChunk> parsedResult = parser.parse(message, 0);
        SdesChunk parsedChunk = parsedResult.packet();

        assertEquals(ssrc, parsedChunk.getSsrc());
        assertEquals(3, parsedChunk.getItem().size());
        assertEquals(SdesType.CNAME, parsedChunk.getItem().get(0).getType());
        assertEquals(value, parsedChunk.getItem().get(0).getValue());
        assertNull(parsedChunk.getItem().get(0).getPrefix());
        assertEquals(SdesType.NAME, parsedChunk.getItem().get(1).getType());
        assertEquals(value2, parsedChunk.getItem().get(1).getValue());
        assertNull(parsedChunk.getItem().get(1).getPrefix());
        assertEquals(SdesType.PRIV, parsedChunk.getItem().get(2).getType());
        assertEquals(prefix, parsedChunk.getItem().get(2).getPrefix());
        assertEquals(value3, parsedChunk.getItem().get(2).getValue());
        assertEquals(32, parsedResult.nextOffset());
    }
}
