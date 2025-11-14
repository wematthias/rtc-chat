package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.sdes;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes.SdesItem;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.sdes.SdesType;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class SdesItemParser {

    public SdesItem parse(byte[] message, int offset) {
        int typeCode = message[offset] & 0xff;
        Optional<SdesType> optionalType = SdesType.fromCode(typeCode);
        if (optionalType.isEmpty()) throw new IllegalArgumentException("Unknown SDES packet type: " + typeCode);
        SdesType type = optionalType.get();
        int length = message[offset + 1] & 0xff;
        if (!type.equals(SdesType.PRIV)) {
            String value = new String(message, offset + 2, length, StandardCharsets.UTF_8);
            return new SdesItem.Builder()
                    .type(type)
                    .value(value)
                    .build();
        } else {
            int prefixLength = message[offset + 2] & 0xff;
            String prefix = new String(message, offset + 3, prefixLength, StandardCharsets.UTF_8);
            String value = new String(message, offset + 3 + prefixLength, length - 1 - prefixLength, StandardCharsets.UTF_8);
            return new SdesItem.Builder()
                    .type(type)
                    .prefix(prefix)
                    .value(value)
                    .build();
        }
    }
}
