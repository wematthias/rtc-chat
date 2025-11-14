package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.report;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report.ReportBlock;

public class ReportBlockParser {

    public ReportBlock parse(byte[] message, int offset) {
        int ssrc = (message[offset + 0] & 0xff) << 24 | (message[offset + 1] & 0xff) << 16 | (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        int fraction = message[offset + 4] & 0xff;
        int lost = (message[offset + 5] & 0xff) << 16 | (message[offset + 6] & 0xff) << 8 | (message[offset + 7] & 0xff);
        if ((message[offset + 5] & 0xff) >> 7 == 1) lost |= 0xff000000;
        int highest = (message[offset + 8] & 0xff) << 24 | (message[offset + 9] & 0xff) << 16 | (message[offset + 10] & 0xff) << 8 | (message[offset + 11] & 0xff);
        int jitter = (message[offset + 12] & 0xff) << 24 | (message[offset + 13] & 0xff) << 16 | (message[offset + 14] & 0xff) << 8 | (message[offset + 15] & 0xff);
        int last = (message[offset + 16] & 0xff) << 24 | (message[offset + 17] & 0xff) << 16 | (message[offset + 18] & 0xff) << 8 | (message[offset + 19] & 0xff);
        int delay = (message[offset + 20] & 0xff) << 24 | (message[offset + 21] & 0xff) << 16 | (message[offset + 22] & 0xff) << 8 | (message[offset + 23] & 0xff);
        return new ReportBlock.Builder()
                .ssrc(ssrc)
                .fractionLost(fraction)
                .packetsLost(lost)
                .highestSequence(highest)
                .jitter(jitter)
                .lastSenderReportTimestamp(last)
                .delay(delay)
                .build();
    }
}
