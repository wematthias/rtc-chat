package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.report;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common.RtcpPacket;
import eu.weidenthaler.rtc_chat.sfu.utils.ByteBuilder;

import java.util.ArrayList;
import java.util.List;

public class SenderReport extends RtcpPacket {
    private static final int PADDING = 0;
    public static final int PT = 200;
    private static final int BITS_IN_BYTE = 8;

    private final int sender;
    private final SenderInfo senderInfo;
    private final List<ReportBlock> reportBlock;

    public static class Builder {
        private int sender;
        private SenderInfo senderInfo;
        private List<ReportBlock> reportBlock = new ArrayList<>();

        public Builder sender(int sender) {
            this.sender = sender;
            return this;
        }

        public Builder senderInfo(SenderInfo senderInfo) {
            this.senderInfo = senderInfo;
            return this;
        }

        public Builder reportBlock(List<ReportBlock> reportBlock) {
            this.reportBlock = reportBlock;
            return this;
        }

        public SenderReport build() {
            return new SenderReport(this);
        }
    }

    private SenderReport(Builder builder) {
        sender = builder.sender;
        senderInfo = builder.senderInfo;
        reportBlock = builder.reportBlock;
    }

    @Override
    public byte[] getMessage() {
        int packetLength = 64 + BITS_IN_BYTE * senderInfo.getMessage().length;
        for (ReportBlock rp : reportBlock) {
            packetLength += BITS_IN_BYTE * rp.getMessage().length;
        }
        ByteBuilder bb = new ByteBuilder(packetLength / BITS_IN_BYTE);
        bb.setInt(0, 2, VERSION);
        bb.setInt(2, 3, PADDING);
        bb.setInt(3, 8, reportBlock.size());
        bb.setInt(8, 16, PT);
        int length = 32;
        length += senderInfo.getMessage().length * BITS_IN_BYTE;
        for (ReportBlock rp : reportBlock) {
            length += rp.getMessage().length * BITS_IN_BYTE;
        }
        bb.setInt(16, 32, length / 32);
        bb.setInt(32, 64, sender);
        bb.setBytes(64, 64 + BITS_IN_BYTE * senderInfo.getMessage().length, senderInfo.getMessage());
        int reportStart = 64 + BITS_IN_BYTE * senderInfo.getMessage().length;
        for (ReportBlock rp : reportBlock) {
            int reportEnd = reportStart + BITS_IN_BYTE * rp.getMessage().length;
            bb.setBytes(reportStart, reportEnd, rp.getMessage());
            reportStart = reportEnd;
        }
        return bb.get();
    }

    public int getSender() {
        return sender;
    }

    public SenderInfo getSenderInfo() {
        return senderInfo;
    }

    public List<ReportBlock> getReportBlock() {
        return reportBlock;
    }
}
