package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpPacket;
import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

import java.util.ArrayList;
import java.util.List;

public class SdesPacket extends RtcpPacket {
    private static final int PADDING = 0;
    public static final int PT = 202;
    private static final int BITS_IN_BYTE = 8;

    private final List<SdesChunk> chunk;

    public static class Builder {
        private List<SdesChunk> chunk = new ArrayList<>();

        public Builder chunk(List<SdesChunk> chunk) {
            this.chunk = chunk;
            return this;
        }

        public SdesPacket build() {
            return new SdesPacket(this);
        }
    }

    private SdesPacket(Builder builder) {
        chunk = builder.chunk;
    }

    @Override
    public byte[] getMessage() {
        List<byte[]> chunkBytes = chunk.stream().map(SdesChunk::getMessage).toList();
        int chunkBytesLength = chunkBytes.stream().mapToInt(i -> i.length).sum();

        ByteBuilder bb = new ByteBuilder(4 + chunkBytesLength);
        bb.setInt(0, 2, VERSION);
        bb.setInt(2, 3, PADDING);
        bb.setInt(3, 8, chunk.size());
        bb.setInt(8, 16, PT);
        bb.setInt(16, 32, chunkBytesLength / 4);
        int position = 32;
        for (byte[] chunkByte : chunkBytes) {
            bb.setBytes(position, position + 8 * chunkByte.length, chunkByte);
            position += 8 * chunkByte.length;
        }
        return bb.get();
    }

    public List<SdesChunk> getChunk() {
        return chunk;
    }
}
