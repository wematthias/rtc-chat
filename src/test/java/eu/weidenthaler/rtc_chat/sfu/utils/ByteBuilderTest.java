package eu.weidenthaler.rtc_chat.sfu.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
