package eu.weidenthaler.rtc_chat.sfu.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ByteBuilderTest {

    @Test
    public void testZeroInit() {
        int size = 1;
        ByteBuilder bb = new ByteBuilder(size);

        byte[] result = bb.get();
        assertEquals(0, result[0]);
        assertEquals(size, result.length);
    }

    @Test
    public void testOneBit() {
        ByteBuilder bb = new ByteBuilder(1);

        bb.setBit(7, 1);

        byte[] result = bb.get();
        assertEquals(1, result[0]);
    }

    @Test
    public void testSetBitThrow() {
        ByteBuilder bb = new ByteBuilder(1);

        assertThrows(IllegalArgumentException.class, () -> bb.setBit(7, 2));
    }

    @Test
    public void testTwoByteOneBit() {
        ByteBuilder bb = new ByteBuilder(2);

        bb.setBit(15, 1);

        byte[] result = bb.get();
        assertEquals(0, result[0]);
        assertEquals(1, result[1]);
    }

    @Test
    public void testFirstOneBit() {
        ByteBuilder bb = new ByteBuilder(1);

        bb.setBit(0, 1);

        byte[] result = bb.get();
        assertEquals(128, (result[0] & 0xff));
    }

    @Test
    public void testCancelBit() {
        ByteBuilder bb = new ByteBuilder(2);

        bb.setBit(0, 1);
        bb.setBit(0, 0);

        byte[] result = bb.get();
        assertEquals(0, result[0]);
        assertEquals(0, result[1]);
    }

    @Test
    public void testIndexTooLarge() {
        ByteBuilder bb = new ByteBuilder(2);

        assertThrows(IllegalArgumentException.class, () -> bb.setBit(16, 1));
    }

    @Test
    public void testIndexTooSmall() {
        ByteBuilder bb = new ByteBuilder(2);

        assertThrows(IllegalArgumentException.class, () -> bb.setBit(-1, 1));
    }

    @Test
    public void testSetInt() {
        ByteBuilder bb = new ByteBuilder(1);

        bb.setInt(0, 8, 1);

        byte[] result = bb.get();
        assertEquals(1, result[0]);
    }

    @Test
    public void testSetIntFirstDigits() {
        ByteBuilder bb = new ByteBuilder(4);

        bb.setInt(0, 2, 2);

        byte[] result = bb.get();
        assertEquals(128, (result[0] & 0xff));
    }

    @Test
    public void testIntOverwrite() {
        ByteBuilder bb = new ByteBuilder(1);

        bb.setBit(0, 1);
        bb.setInt(0, 8, 1);

        byte[] result = bb.get();
        assertEquals(1, result[0]);
    }

    @Test
    public void testIntLargeArray() {
        ByteBuilder bb = new ByteBuilder(8);

        bb.setBit(0, 1);
        bb.setInt(0, 64, 1);

        byte[] result = bb.get();
        assertEquals(0, result[0]);
        assertEquals(1, result[7]);
    }

    @Test
    public void testSetIntOutOfRange() {
        ByteBuilder bb = new ByteBuilder(1);

        assertThrows(IllegalArgumentException.class, () -> bb.setInt(-1, 4, 1));
        assertThrows(IllegalArgumentException.class, () -> bb.setInt(0, 9, 1));
    }

    @Test
    public void testIntOutOfRange() {
        ByteBuilder bb = new ByteBuilder(1);

        assertThrows(IllegalArgumentException.class, () -> bb.setInt(0, 2, 7));
    }

    @Test
    public void testSetSignedInt() {
        int value = 33;
        ByteBuilder bb = new ByteBuilder(3);
        bb.setSignedInt(0, 24, value);
        byte[] message = bb.get();
        int messageValue = (message[0] & 0xff) << 16 | (message[1] & 0xff) << 8 | (message[2] & 0xff);
        assertEquals(value, messageValue);
    }

    @Test
    public void testSetPositiveSignedInt() {
        int value = 5;
        ByteBuilder bb = new ByteBuilder(1);
        bb.setSignedInt(4, 8, value);
        byte[] message = bb.get();
        int messageValue = (message[0] & 0xff);
        assertEquals(5, messageValue);
    }

    @Test
    public void testSetNegativeSignedInt() {
        int value = -4;
        ByteBuilder bb = new ByteBuilder(1);
        bb.setSignedInt(4, 8, value);
        byte[] message = bb.get();
        int messageValue = (message[0] & 0xff);
        assertEquals(12, messageValue);
    }

    @Test
    public void testSetTooLargePositiveSignedInt() {
        int value = 8;
        ByteBuilder bb = new ByteBuilder(1);
        assertThrows(IllegalArgumentException.class, () -> bb.setSignedInt(4, 8, value));
    }

    @Test
    public void testSetTooSmallNegativeSignedInt() {
        int value = -9;
        ByteBuilder bb = new ByteBuilder(1);
        assertThrows(IllegalArgumentException.class, () -> bb.setSignedInt(4, 8, value));
    }

    @Test
    public void testSetLargeEdgeCaseSignedInt() {
        int value = 7;
        ByteBuilder bb = new ByteBuilder(1);
        byte[] message = bb.get();
        bb.setSignedInt(4, 8, value);
        int messageValue = (message[0] & 0xff);
        assertEquals(7, messageValue);
    }

    @Test
    public void testSetSmallEdgeCaseSignedInt() {
        int value = -8;
        ByteBuilder bb = new ByteBuilder(1);
        byte[] message = bb.get();
        bb.setSignedInt(4, 8, value);
        int messageValue = (message[0] & 0xff);
        assertEquals(8, messageValue);
    }

    @Test
    public void test32bitSignedInt() {
        int value = -8;
        ByteBuilder bb = new ByteBuilder(4);
        byte[] message = bb.get();
        bb.setSignedInt(0, 32, value);
        int messageValue = (message[0] & 0xff) << 24 | (message[1] & 0xff) << 16 | (message[2] & 0xff) << 8 | (message[3] & 0xff);
        assertEquals(value, messageValue);
    }

    @Test
    public void testMoreThan32bitSignedInt() {
        int value = -8;
        ByteBuilder bb = new ByteBuilder(8);
        assertThrows(IllegalArgumentException.class, () -> bb.setSignedInt(0, 64, value));
    }

    @Test
    public void testSetBytes() {
        byte[] value = new byte[2];
        value[0] = (byte) 0xaa;
        value[1] = (byte) 0xbb;
        ByteBuilder bb = new ByteBuilder(3);

        bb.setBytes(4, 20, value);
        byte[] message = bb.get();

        byte[] expected = new byte[3];
        expected[0] = (byte) 0x0a;
        expected[1] = (byte) 0xab;
        expected[2] = (byte) 0xb0;
        assertArrayEquals(expected, message);
    }

    @Test
    public void testTooLongBytes() {
        byte[] value = new byte[2];
        ByteBuilder bb = new ByteBuilder(3);

        assertThrows(IllegalArgumentException.class, () -> bb.setBytes(4, 8, value));
    }

    @Test
    public void testInvalidBoundaries() {
        byte[] value = new byte[2];
        ByteBuilder bb = new ByteBuilder(3);

        assertThrows(IllegalArgumentException.class, () -> bb.setBytes(-1, 4, value));
        assertThrows(IllegalArgumentException.class, () -> bb.setBytes(20, 26, value));
    }
}
