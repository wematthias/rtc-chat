package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes;

import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

import java.util.ArrayList;
import java.util.List;

public class SdesChunk {
    private final int ssrc;
    private final List<SdesItem> item;

    public static class Builder {
        private int ssrc;
        private List<SdesItem> item = new ArrayList<>();

        public Builder ssrc(int ssrc) {
            this.ssrc = ssrc;
            return this;
        }

        public Builder item(List<SdesItem> item) {
            this.item = item;
            return this;
        }

        public SdesChunk build() {
            return new SdesChunk(this);
        }
    }

    public SdesChunk(Builder builder) {
        ssrc = builder.ssrc;
        item = builder.item;
    }

    public byte[] getMessage() {
        List<byte[]> itemBytes = item.stream().map(SdesItem::getMessage).toList();
        int itemBytesLength = itemBytes.stream().mapToInt(i -> i.length).sum();
        int itemPaddingLength = (itemBytesLength + 1) % 4 == 0 ? 0 : 4 - ((itemBytesLength + 1) % 4);
        int itemBytesLengthWithPadding = itemBytesLength + 1 + itemPaddingLength;

        ByteBuilder bb = new ByteBuilder(4 + itemBytesLengthWithPadding);
        bb.setInt(0, 32, ssrc);
        int position = 32;
        for (byte[] itemByte : itemBytes) {
            bb.setBytes(position, position + 8 * itemByte.length, itemByte);
            position += 8 * itemByte.length;
        }
        return bb.get();
    }

    public int getSsrc() {
        return ssrc;
    }

    public List<SdesItem> getItem() {
        return item;
    }
}
