package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.FeedbackMessageUtil;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.NackPacket;

import java.util.ArrayList;
import java.util.List;

public class NackParser implements FeedbackParser<NackPacket> {

    @Override
    public ParseResult<NackPacket> parse(byte[] message, int offset) {
        int packetSender = FeedbackMessageUtil.packetSender(message, offset);
        int mediaSource = FeedbackMessageUtil.mediaSource(message, offset);
        int packetLength = (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        List<Integer> packetId = new ArrayList<>();
        List<Integer> bitmapLostPackets = new ArrayList<>();
        for (int i = 0; i < packetLength - 2; i++) {
            int id = (message[offset + 12 + i * 4] & 0xff) | (message[offset + 13 + i * 4] & 0xff);
            int blp = (message[offset + 14 + i * 4] & 0xff) | (message[offset + 15 + i * 4] & 0xff);
            packetId.add(id);
            bitmapLostPackets.add(blp);
        }
        return new ParseResult<>(new NackPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets)
                .build(), offset + 4 * (1 + packetLength));
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        int fmt = message[offset] & 0x1f;
        int pt = message[offset + 1] & 0xff;
        return fmt == NackPacket.FMT && pt == NackPacket.PT;
    }
}
