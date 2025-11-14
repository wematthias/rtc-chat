package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.FeedbackMessageUtil;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.PliPacket;

public class PliParser implements FeedbackParser<PliPacket> {
    @Override
    public ParseResult<PliPacket> parse(byte[] message, int offset) {
        int packetLength = (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        int packetSender = FeedbackMessageUtil.packetSender(message, offset);
        int mediaSource = FeedbackMessageUtil.mediaSource(message, offset);
        return new ParseResult<>(new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build(), 4 * (1 + packetLength));
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        int fmt = message[offset] & 0x1f;
        int pt = message[offset + 1] & 0xff;
        return fmt == PliPacket.FMT && pt == PliPacket.PT;
    }
}
