package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import java.util.ArrayList;
import java.util.List;

public class SenderReportParser {

    public SenderReport parse(byte[] message, int offset) {
        int sender = (message[offset + 4] & 0xff) << 24 | (message[offset + 5] & 0xff) << 16 | (message[offset + 6] & 0xff) << 8 | (message[offset + 7] & 0xff);
        SenderInfo senderInfo = new SenderInfoParser().parse(message, 8);
        int reportBlockCount = message[offset] & 0b0001_1111;
        List<ReportBlock> reportBlocks = new ArrayList<>();
        for (int i = 0; i < reportBlockCount; i++) {
            reportBlocks.add(new ReportBlockParser().parse(message, offset + 8 + 20 + 24 * i));
        }
        return new SenderReport.Builder()
                .sender(sender)
                .senderInfo(senderInfo)
                .reportBlock(reportBlocks)
                .build();
    }
}
