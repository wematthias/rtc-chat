package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.report;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report.SenderInfo;

public class SenderInfoParser {

    public SenderInfo parse(byte[] message, int offset) {
        int timestampMsw = (message[offset] & 0xff) << 24 |  (message[offset + 1] & 0xff) << 16 | (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        int timestampLsw = (message[offset + 4] & 0xff) << 24 |  (message[offset + 5] & 0xff) << 16 | (message[offset + 6] & 0xff) << 8 | (message[offset + 7] & 0xff);
        int rtpTimestamp = (message[offset + 8] & 0xff) << 24 |  (message[offset + 9] & 0xff) << 16 | (message[offset + 10] & 0xff) << 8 | (message[offset + 11] & 0xff);
        int packetCount = (message[offset + 12] & 0xff) << 24 |  (message[offset + 13] & 0xff) << 16 | (message[offset + 14] & 0xff) << 8 | (message[offset + 15] & 0xff);
        int octetCount = (message[offset + 16] & 0xff) << 24 |  (message[offset + 17] & 0xff) << 16 | (message[offset + 18] & 0xff) << 8 | (message[offset + 19] & 0xff);
        return new SenderInfo.Builder()
                .timestampMsw(timestampMsw)
                .timestampLsw(timestampLsw)
                .rtpTimestamp(rtpTimestamp)
                .packetCount(packetCount)
                .octetCount(octetCount)
                .build();
    }
}
