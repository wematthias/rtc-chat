package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.report;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.ReceiverReport;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.ReportBlock;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.report.ReceiverReportParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ReceiverReportParserTest {
    @Test
    public void testReceiverReportContent() {
        int reporter = 456;

        int ssrc = 123;
        int fractionLost = 100;
        int packetsLost = 77;
        int highestSequence = 3300;
        int jitter = 33;
        int lastSenderReportTimestamp = 7744;
        int delay = 0;
        ReportBlock rp1 = new ReportBlock.Builder()
                .ssrc(ssrc)
                .fractionLost(fractionLost)
                .packetsLost(packetsLost)
                .highestSequence(highestSequence)
                .jitter(jitter)
                .lastSenderReportTimestamp(lastSenderReportTimestamp)
                .delay(delay)
                .build();
        int ssrc2 = 1231;
        int fractionLost2 = 102;
        int packetsLost2 = -771;
        int highestSequence2 = 33001;
        int jitter2 = 331;
        int lastSenderReportTimestamp2 = 77441;
        int delay2 = 1;
        ReportBlock rp2 = new ReportBlock.Builder()
                .ssrc(ssrc2)
                .fractionLost(fractionLost2)
                .packetsLost(packetsLost2)
                .highestSequence(highestSequence2)
                .jitter(jitter2)
                .lastSenderReportTimestamp(lastSenderReportTimestamp2)
                .delay(delay2)
                .build();

        ReceiverReport rr = new ReceiverReport.Builder()
                .reporter(reporter)
                .reportBlock(List.of(rp1, rp2))
                .build();

        byte[] message = rr.getMessage();

        ReceiverReportParser parser = new ReceiverReportParser();
        ParseResult<ReceiverReport> result = parser.parse(message, 0);
        ReceiverReport report = result.packet();
        List<ReportBlock> reportBlock = report.getReportBlock();

        assertEquals(reporter, report.getReporter());
        assertEquals(ssrc, reportBlock.get(0).getSsrc());
        assertEquals(fractionLost, reportBlock.get(0).getFractionLost());
        assertEquals(packetsLost, reportBlock.get(0).getPacketsLost());
        assertEquals(highestSequence, reportBlock.get(0).getHighestSequence());
        assertEquals(jitter, reportBlock.get(0).getJitter());
        assertEquals(lastSenderReportTimestamp, reportBlock.get(0).getLastSenderReportTimestamp());
        assertEquals(delay, reportBlock.get(0).getDelay());
        assertEquals(ssrc2, reportBlock.get(1).getSsrc());
        assertEquals(0, reportBlock.get(1).getFractionLost());
        assertEquals(packetsLost2, reportBlock.get(1).getPacketsLost());
        assertEquals(highestSequence2, reportBlock.get(1).getHighestSequence());
        assertEquals(jitter2, reportBlock.get(1).getJitter());
        assertEquals(lastSenderReportTimestamp2, reportBlock.get(1).getLastSenderReportTimestamp());
        assertEquals(delay2, reportBlock.get(1).getDelay());
        assertEquals(8 + 2 * 6 * 4, result.nextOffset());
    }

    @Test
    public void testEmptyReceiverReportContent() {
        int reporter = 456;
        ReceiverReport rr = new ReceiverReport.Builder()
                .reporter(reporter)
                .build();
        byte[] message = rr.getMessage();

        ReceiverReportParser parser = new ReceiverReportParser();
        ReceiverReport report = parser.parse(message, 0).packet();
        List<ReportBlock> reportBlock = report.getReportBlock();

        assertEquals(reporter, report.getReporter());
        assertEquals(0, reportBlock.size());
    }

    @Test
    public void testReceiverReportCanParse() {
        int reporter = 456;
        ReceiverReport rr = new ReceiverReport.Builder()
                .reporter(reporter)
                .build();
        byte[] message = rr.getMessage();

        ReceiverReportParser parser = new ReceiverReportParser();

        assertTrue(parser.canParse(message, 0));
        assertFalse(parser.canParse(message, 1));
    }
}
