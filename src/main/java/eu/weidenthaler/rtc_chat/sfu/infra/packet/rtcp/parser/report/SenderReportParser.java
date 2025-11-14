package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.report;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report.ReportBlock;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report.SenderInfo;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report.SenderReport;

import java.util.ArrayList;
import java.util.List;

public class SenderReportParser implements RtcpParser<SenderReport> {

    private final SenderInfoParser senderInfoParser;
    private final ReportBlockParser reportBlockParser;

    public SenderReportParser() {
        senderInfoParser = new SenderInfoParser();
        reportBlockParser = new ReportBlockParser();
    }

    @Override
    public ParseResult<SenderReport> parse(byte[] message, int offset) {
        int packetLength = (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        int sender = (message[offset + 4] & 0xff) << 24 | (message[offset + 5] & 0xff) << 16 | (message[offset + 6] & 0xff) << 8 | (message[offset + 7] & 0xff);
        SenderInfo senderInfo = senderInfoParser.parse(message, 8);
        int reportBlockCount = message[offset] & 0b0001_1111;
        List<ReportBlock> reportBlocks = new ArrayList<>();
        for (int i = 0; i < reportBlockCount; i++) {
            reportBlocks.add(reportBlockParser.parse(message, offset + 8 + 20 + 24 * i));
        }
        return new ParseResult<>(new SenderReport.Builder()
                .sender(sender)
                .senderInfo(senderInfo)
                .reportBlock(reportBlocks)
                .build(), 4 * (1 + packetLength));
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        int pt = message[offset + 1] & 0xff;
        return pt == SenderReport.PT;
    }
}
