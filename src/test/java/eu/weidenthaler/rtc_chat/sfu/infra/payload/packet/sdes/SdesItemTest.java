package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesItem;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.sdes.SdesType;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SdesItemTest {

    @Test
    public void testCnameContent() {
        String value = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.CNAME)
                .value(value)
                .build();

        byte[] message = item.getMessage();
        int type = message[0] & 0xff;
        int length = message[1] & 0xff;
        String messageValue = new String(message, 2, length, StandardCharsets.UTF_8);

        assertEquals(1, type);
        assertEquals(4, length);
        assertEquals(2 + 4, message.length);
        assertEquals(value, messageValue);
    }

    @Test
    public void testNameContent() {
        String value = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.NAME)
                .value(value)
                .build();

        byte[] message = item.getMessage();
        int type = message[0] & 0xff;
        int length = message[1] & 0xff;
        String messageValue = new String(message, 2, length, StandardCharsets.UTF_8);

        assertEquals(2, type);
        assertEquals(4, length);
        assertEquals(2 + 4, message.length);
        assertEquals(value, messageValue);
    }

    @Test
    public void testEmailContent() {
        String value = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.EMAIL)
                .value(value)
                .build();

        byte[] message = item.getMessage();
        int type = message[0] & 0xff;
        int length = message[1] & 0xff;
        String messageValue = new String(message, 2, length, StandardCharsets.UTF_8);

        assertEquals(3, type);
        assertEquals(4, length);
        assertEquals(2 + 4, message.length);
        assertEquals(value, messageValue);
    }

    @Test
    public void testPhoneContent() {
        String value = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.PHONE)
                .value(value)
                .build();

        byte[] message = item.getMessage();
        int type = message[0] & 0xff;
        int length = message[1] & 0xff;
        String messageValue = new String(message, 2, length, StandardCharsets.UTF_8);

        assertEquals(4, type);
        assertEquals(4, length);
        assertEquals(2 + 4, message.length);
        assertEquals(value, messageValue);
    }

    @Test
    public void testLocContent() {
        String value = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.LOC)
                .value(value)
                .build();

        byte[] message = item.getMessage();
        int type = message[0] & 0xff;
        int length = message[1] & 0xff;
        String messageValue = new String(message, 2, length, StandardCharsets.UTF_8);

        assertEquals(5, type);
        assertEquals(4, length);
        assertEquals(2 + 4, message.length);
        assertEquals(value, messageValue);
    }

    @Test
    public void testToolContent() {
        String value = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.TOOL)
                .value(value)
                .build();

        byte[] message = item.getMessage();
        int type = message[0] & 0xff;
        int length = message[1] & 0xff;
        String messageValue = new String(message, 2, length, StandardCharsets.UTF_8);

        assertEquals(6, type);
        assertEquals(4, length);
        assertEquals(2 + 4, message.length);
        assertEquals(value, messageValue);
    }

    @Test
    public void testNoteContent() {
        String value = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.NOTE)
                .value(value)
                .build();

        byte[] message = item.getMessage();
        int type = message[0] & 0xff;
        int length = message[1] & 0xff;
        String messageValue = new String(message, 2, length, StandardCharsets.UTF_8);

        assertEquals(7, type);
        assertEquals(4, length);
        assertEquals(2 + 4, message.length);
        assertEquals(value, messageValue);
    }

    @Test
    public void testPrivateExtensionContent() {
        String prefix = "HiasPE";
        String value = "Hias";

        SdesItem item = new SdesItem.Builder()
                .type(SdesType.PRIV)
                .prefix(prefix)
                .value(value)
                .build();

        byte[] message = item.getMessage();
        int type = message[0] & 0xff;
        int length = message[1] & 0xff;
        int prefixLength = message[2] & 0xff;
        String messagePrefix = new String(message, 3, prefixLength, StandardCharsets.UTF_8);
        String messageValue = new String(message, 9, length - 1 - prefixLength, StandardCharsets.UTF_8);

        assertEquals(8, type);
        assertEquals(11, length);
        assertEquals(6, prefixLength);
        assertEquals(13, message.length);
        assertEquals(prefix, messagePrefix);
        assertEquals(value, messageValue);
    }
}
