package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.bye;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.bye.ByePacket;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ByeParser implements RtcpParser<ByePacket> {

    @Override
    public ParseResult<ByePacket> parse(byte[] message, int offset) {
        int sourceCount = message[offset] & 0b0001_1111;
        int length = (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        List<Integer> ssrcList = new ArrayList<>();
        for (int i = 0; i < sourceCount; i++) {
            int ssrc = (message[offset + 4 + 4 * i] & 0xff) << 24 | (message[offset + 5 + 4 * i] & 0xff) << 16 | (message[offset + 6 + 4 * i] & 0xff) << 8 | (message[offset + 7 + 4 * i] & 0xff);
            ssrcList.add(ssrc);
        }
        String reason = null;
        if (length > 1 + sourceCount) {
            int reasonLength = message[offset + 4 + 4 * sourceCount] & 0xff;
            reason = new String(message, offset + 4 + 4 * sourceCount + 1, reasonLength, StandardCharsets.UTF_8);
        }
        return new ParseResult<>(new ByePacket.Builder()
                .ssrc(ssrcList)
                .reason(reason)
                .build(), offset + 4 * (1 + length));
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        int pt = message[offset + 1] & 0xff;
        return pt == ByePacket.PT;
    }
}
