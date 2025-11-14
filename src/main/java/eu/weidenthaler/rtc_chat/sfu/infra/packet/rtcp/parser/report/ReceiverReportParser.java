package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.report;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report.ReceiverReport;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report.ReportBlock;

import java.util.ArrayList;
import java.util.List;

public class ReceiverReportParser implements RtcpParser<ReceiverReport> {

    private final ReportBlockParser reportBlockParser;

    public ReceiverReportParser() {
        reportBlockParser = new ReportBlockParser();
    }

    @Override
    public ParseResult<ReceiverReport> parse(byte[] message, int offset) {
        int packetLength = (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        int reporter = (message[offset + 4] & 0xff) << 24 | (message[offset + 5] & 0xff) << 16 | (message[offset + 6] & 0xff) << 8 | (message[offset + 7] & 0xff);
        int reportBlockCount = message[offset] & 0b0001_1111;
        List<ReportBlock> reportBlocks = new ArrayList<>();
        for (int i = 0; i < reportBlockCount; i++) {
            reportBlocks.add(reportBlockParser.parse(message, offset + 8 + 24 * i));
        }
        return new ParseResult<>(new ReceiverReport.Builder()
                .reporter(reporter)
                .reportBlock(reportBlocks)
                .build(), offset + 4 * (packetLength + 1));
    }

    @Override
    public boolean canParse(byte[] message, int offset) {
        int pt = message[offset + 1] & 0xff;
        return pt == ReceiverReport.PT;
    }
}
