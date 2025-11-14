package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesItem;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesType;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.sdes.SdesItemParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SdesItemParserTest {

    @Test
    public void testCnameContent() {
        String value = "Hias";
        SdesType type = SdesType.CNAME;
        SdesItem item = new SdesItem.Builder()
                .type(type)
                .value(value)
                .build();
        byte[] message = item.getMessage();

        SdesItemParser parser = new SdesItemParser();
        SdesItem parsedItem = parser.parse(message, 0);

        assertEquals(type, parsedItem.getType());
        assertEquals(value, parsedItem.getValue());
    }

    @Test
    public void testNameContent() {
        String value = "Hias";
        SdesType type = SdesType.NAME;
        SdesItem item = new SdesItem.Builder()
                .type(type)
                .value(value)
                .build();
        byte[] message = item.getMessage();

        SdesItemParser parser = new SdesItemParser();
        SdesItem parsedItem = parser.parse(message, 0);

        assertEquals(type, parsedItem.getType());
        assertEquals(value, parsedItem.getValue());
    }

    @Test
    public void testEmailContent() {
        String value = "Hias";
        SdesType type = SdesType.EMAIL;
        SdesItem item = new SdesItem.Builder()
                .type(type)
                .value(value)
                .build();
        byte[] message = item.getMessage();

        SdesItemParser parser = new SdesItemParser();
        SdesItem parsedItem = parser.parse(message, 0);

        assertEquals(type, parsedItem.getType());
        assertEquals(value, parsedItem.getValue());
    }

    @Test
    public void testPhoneContent() {
        String value = "Hias";
        SdesType type = SdesType.PHONE;
        SdesItem item = new SdesItem.Builder()
                .type(type)
                .value(value)
                .build();
        byte[] message = item.getMessage();

        SdesItemParser parser = new SdesItemParser();
        SdesItem parsedItem = parser.parse(message, 0);

        assertEquals(type, parsedItem.getType());
        assertEquals(value, parsedItem.getValue());
    }

    @Test
    public void testLocContent() {
        String value = "Hias";
        SdesType type = SdesType.LOC;
        SdesItem item = new SdesItem.Builder()
                .type(type)
                .value(value)
                .build();
        byte[] message = item.getMessage();

        SdesItemParser parser = new SdesItemParser();
        SdesItem parsedItem = parser.parse(message, 0);

        assertEquals(type, parsedItem.getType());
        assertEquals(value, parsedItem.getValue());
    }

    @Test
    public void testToolContent() {
        String value = "Hias";
        SdesType type = SdesType.TOOL;
        SdesItem item = new SdesItem.Builder()
                .type(type)
                .value(value)
                .build();
        byte[] message = item.getMessage();

        SdesItemParser parser = new SdesItemParser();
        SdesItem parsedItem = parser.parse(message, 0);

        assertEquals(type, parsedItem.getType());
        assertEquals(value, parsedItem.getValue());
    }

    @Test
    public void testNoteContent() {
        String value = "Hias";
        SdesType type = SdesType.NOTE;
        SdesItem item = new SdesItem.Builder()
                .type(type)
                .value(value)
                .build();
        byte[] message = item.getMessage();

        SdesItemParser parser = new SdesItemParser();
        SdesItem parsedItem = parser.parse(message, 0);

        assertEquals(type, parsedItem.getType());
        assertEquals(value, parsedItem.getValue());
    }

    @Test
    public void testPrivContent() {
        String prefix = "HiasPE";
        String value = "Hias";
        SdesType type = SdesType.PRIV;
        SdesItem item = new SdesItem.Builder()
                .type(type)
                .prefix(prefix)
                .value(value)
                .build();
        byte[] message = item.getMessage();

        SdesItemParser parser = new SdesItemParser();
        SdesItem parsedItem = parser.parse(message, 0);

        assertEquals(type, parsedItem.getType());
        assertEquals(prefix, parsedItem.getPrefix());
        assertEquals(value, parsedItem.getValue());
    }

    @Test
    public void testUnknownType() {
        String value = "Hias";
        SdesItem item = new SdesItem.Builder()
                .type(SdesType.CNAME)
                .value(value)
                .build();
        byte[] message = item.getMessage();
        message[0] = 10;

        SdesItemParser parser = new SdesItemParser();
        assertThrows(IllegalArgumentException.class, () -> parser.parse(message, 0));

    }
}
