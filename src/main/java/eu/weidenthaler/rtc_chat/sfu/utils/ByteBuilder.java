package eu.weidenthaler.rtc_chat.sfu.utils;

public class ByteBuilder {
    private static final int BITS_IN_BYTE = 8;
    private static final int BYTES_IN_INT = 4;
    private final byte[] array;

    public ByteBuilder(int size) {
        this.array = new byte[size];
    }

    public void setBit(int bit, int value) {
        if (bit >= array.length * BITS_IN_BYTE || bit < 0) {
            throw new IllegalArgumentException("Index " + bit + " out of range.");
        }
        if (value == 1) {
            array[bit / BITS_IN_BYTE] |= (byte) (1 << ((BITS_IN_BYTE - 1) - (bit % BITS_IN_BYTE)));
        } else if (value == 0) {
            array[bit / BITS_IN_BYTE] &= (byte) ~(1 << ((BITS_IN_BYTE - 1) - (bit % BITS_IN_BYTE)));
        } else {
            throw new IllegalArgumentException("Set bit value has to be 0 or 1.");
        }
    }

    public void setInt(int from, int to, int value) {
        if ((to - from) < BITS_IN_BYTE * BYTES_IN_INT && value >> (to - from) != 0) {
            throw new IllegalArgumentException("Value contains unused bits.");
        }
        for (int i = 0; i < to - from ; i++) {
            int bit = 0;
            if (i < BITS_IN_BYTE * BYTES_IN_INT) {
                bit = (value >> i) & 0x1;
            }
            setBit(to - i - 1, bit);
        }
    }

    public void setSignedInt(int from, int to, int value) {
        if (value > ((1 << (to - from - 1)) - 1)) throw new IllegalArgumentException("Signed int is too large");
        else if (value < -(1 << (to - from - 1))) throw new IllegalArgumentException("Signed int is too small");
        setInt(from, to, reduceBits(value, to - from));
    }

    private static int reduceBits(int value, int bitCount) {
        if (bitCount > BITS_IN_BYTE * BYTES_IN_INT) throw new IllegalArgumentException("Cannot reduce int to more than 32 bits");
        else if (bitCount == BITS_IN_BYTE * BYTES_IN_INT) return value;
        return value & ((1 << bitCount) - 1);
    }

    public void setBytes(int from, int to, byte[] value) {
        if (value.length * BITS_IN_BYTE > to - from) throw new IllegalArgumentException("Cannot set byte, value too long");
        for (int i = 0; i < to - from; i++) {
            int valueByte = value[i / BITS_IN_BYTE] & 0xff;
            int bit = (valueByte >> ((BITS_IN_BYTE - 1) - (i % BITS_IN_BYTE))) & 1;
            setBit(from + i, bit);
        }
    }

    public byte[] get() {
        return array;
    }
}
