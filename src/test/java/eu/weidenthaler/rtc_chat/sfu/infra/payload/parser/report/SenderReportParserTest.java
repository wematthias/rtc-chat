package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.report;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.ReportBlock;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.SenderInfo;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.SenderReport;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.report.SenderReportParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SenderReportParserTest {

    @Test
    public void testSenderReportContent() {
        int sender = 123;
        int timestampMsw = 131111;
        int timestampLsw = 14;
        int rtpTimestamp = 15;
        int packetCount = 230;
        int octetCount = 20;
        SenderInfo si = new SenderInfo.Builder()
                .timestampMsw(timestampMsw)
                .timestampLsw(timestampLsw)
                .rtpTimestamp(rtpTimestamp)
                .packetCount(packetCount)
                .octetCount(octetCount)
                .build();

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

        SenderReport sr = new SenderReport.Builder()
                .sender(sender)
                .senderInfo(si)
                .reportBlock(List.of(rp1, rp2))
                .build();

        byte[] message = sr.getMessage();

        SenderReportParser parser = new SenderReportParser();
        ParseResult<SenderReport> result = parser.parse(message, 0);
        SenderReport report = result.packet();
        SenderInfo info = report.getSenderInfo();
        List<ReportBlock> reportBlock = report.getReportBlock();

        assertEquals(sender, report.getSender());
        assertEquals(timestampMsw, info.getTimestampMsw());
        assertEquals(timestampLsw, info.getTimestampLsw());
        assertEquals(rtpTimestamp, info.getRtpTimestamp());
        assertEquals(packetCount, info.getPacketCount());
        assertEquals(octetCount, info.getOctetCount());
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
        assertEquals(8 + 20 + 2 * 6 * 4, result.nextOffset());
    }

    @Test
    public void testEmptySenderReportContent() {
        int sender = 123;
        int timestampMsw = 131111;
        int timestampLsw = 14;
        int rtpTimestamp = 15;
        int packetCount = 230;
        int octetCount = 20;
        SenderInfo si = new SenderInfo.Builder()
                .timestampMsw(timestampMsw)
                .timestampLsw(timestampLsw)
                .rtpTimestamp(rtpTimestamp)
                .packetCount(packetCount)
                .octetCount(octetCount)
                .build();

        SenderReport sr = new SenderReport.Builder()
                .sender(sender)
                .senderInfo(si)
                .build();
        byte[] message = sr.getMessage();

        SenderReportParser parser = new SenderReportParser();
        SenderReport report = parser.parse(message, 0).packet();
        SenderInfo info = report.getSenderInfo();
        List<ReportBlock> reportBlock = report.getReportBlock();

        assertEquals(sender, report.getSender());
        assertEquals(timestampMsw, info.getTimestampMsw());
        assertEquals(timestampLsw, info.getTimestampLsw());
        assertEquals(rtpTimestamp, info.getRtpTimestamp());
        assertEquals(packetCount, info.getPacketCount());
        assertEquals(octetCount, info.getOctetCount());
        assertEquals(0, reportBlock.size());
    }

    @Test
    public void testSenderReportCanParse() {
        int sender = 123;
        int timestampMsw = 131111;
        int timestampLsw = 14;
        int rtpTimestamp = 15;
        int packetCount = 230;
        int octetCount = 20;
        SenderInfo si = new SenderInfo.Builder()
                .timestampMsw(timestampMsw)
                .timestampLsw(timestampLsw)
                .rtpTimestamp(rtpTimestamp)
                .packetCount(packetCount)
                .octetCount(octetCount)
                .build();

        SenderReport sr = new SenderReport.Builder()
                .sender(sender)
                .senderInfo(si)
                .build();
        byte[] message = sr.getMessage();

        SenderReportParser parser = new SenderReportParser();

        assertTrue(parser.canParse(message, 0));
        assertFalse(parser.canParse(message, 1));
    }
}
