package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpPacket;
import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

import java.util.ArrayList;
import java.util.List;

public class ReceiverReport extends RtcpPacket {
    private static final int PADDING = 0;
    public static final int PT = 201;
    private static final int BITS_IN_BYTE = 8;

    private final int reporter;
    private final List<ReportBlock> reportBlock;

    public static class Builder {
        private int reporter;
        private List<ReportBlock> reportBlock = new ArrayList<>();

        public Builder reporter(int reporter) {
            this.reporter = reporter;
            return this;
        }

        public Builder reportBlock(List<ReportBlock> reportBlock) {
            this.reportBlock = reportBlock;
            return this;
        }

        public ReceiverReport build() {
            return new ReceiverReport(this);
        }
    }

    private ReceiverReport(Builder builder) {
        reporter = builder.reporter;
        reportBlock = builder.reportBlock;
    }

    @Override
    public byte[] getMessage() {
        int packetLength = 64;
        for (ReportBlock rp : reportBlock) {
            packetLength += BITS_IN_BYTE * rp.getMessage().length;
        }
        ByteBuilder bb = new ByteBuilder(packetLength / BITS_IN_BYTE);
        bb.setInt(0, 2, VERSION);
        bb.setInt(2, 3, PADDING);
        bb.setInt(3, 8, reportBlock.size());
        bb.setInt(8, 16, PT);
        int length = 32;
        for (ReportBlock rp : reportBlock) {
            length += rp.getMessage().length * BITS_IN_BYTE;
        }
        bb.setInt(16, 32, length / 32);
        bb.setInt(32, 64, reporter);
        int reportStart = 64;
        for (ReportBlock rp : reportBlock) {
            int reportEnd = reportStart + BITS_IN_BYTE * rp.getMessage().length;
            bb.setBytes(reportStart, reportEnd, rp.getMessage());
            reportStart = reportEnd;
        }
        return bb.get();
    }

    public int getReporter() {
        return reporter;
    }

    public List<ReportBlock> getReportBlock() {
        return reportBlock;
    }
}
