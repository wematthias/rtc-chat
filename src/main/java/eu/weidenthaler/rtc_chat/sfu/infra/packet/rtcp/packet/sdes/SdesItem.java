package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes;

import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

import java.nio.charset.StandardCharsets;

public class SdesItem {
    private final SdesType type;
    private final String value;
    private final String prefix;

    public static class Builder {
        private SdesType type;
        private String value;
        private String prefix;

        public Builder type(SdesType type) {
            this.type = type;
            return this;
        }

        public Builder value(String value) {
            this.value = value;
            return this;
        }

        public Builder prefix(String prefix) {
            this.prefix = prefix;
            return this;
        }

        public SdesItem build() {
            return new SdesItem(this);
        }
    }

    public SdesItem(Builder builder) {
        type = builder.type;
        value = builder.value;
        prefix = builder.prefix;
    }

    public byte[] getMessage() {
        byte[] prefixBytes = null;
        int prefixLength = 0;
        if (prefix != null) {
            prefixBytes = prefix.getBytes(StandardCharsets.UTF_8);
            prefixLength = 1 + prefixBytes.length;
        }
        byte[] valueBytes = value.getBytes(StandardCharsets.UTF_8);
        ByteBuilder bb = new ByteBuilder(2 + prefixLength + valueBytes.length);
        bb.setInt(0, 8, type.code());
        bb.setInt(8, 16, prefixLength + valueBytes.length);
        int position = 16;
        if (prefix != null) {
            bb.setInt(position, position + 8, prefixBytes.length);
            position += 8;
            bb.setBytes(position, position + 8 * prefixBytes.length, prefixBytes);
            position += 8 * prefixBytes.length;
        }
        bb.setBytes(position, position + 8 * valueBytes.length, valueBytes);
        return bb.get();
    }

    public SdesType getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public String getPrefix() {
        return prefix;
    }
}
