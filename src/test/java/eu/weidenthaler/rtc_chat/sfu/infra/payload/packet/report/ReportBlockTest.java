package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.ReportBlock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReportBlockTest {

    @Test
    public void testCreateReportBlock() {
        int ssrc = 123;
        int fractionLost = 100;
        int packetsLost = 77;
        int highestSequence = 3300;
        int jitter = 33;
        int lastSenderReportTimestamp = 7744;
        int delay = 0;

        ReportBlock rp = new ReportBlock.Builder()
                .ssrc(ssrc)
                .fractionLost(fractionLost)
                .packetsLost(packetsLost)
                .highestSequence(highestSequence)
                .jitter(jitter)
                .lastSenderReportTimestamp(lastSenderReportTimestamp)
                .delay(delay)
                .build();

        byte[] message = rp.getMessage();
        int messageSsrc = (message[0] & 0xff) << 24 | (message[1] & 0xff) << 16 | (message[2] & 0xff) << 8 | (message[3] & 0xff);
        int messageFraction = message[4] & 0xff;
        int messageLost = (message[5] & 0xff) << 16 | (message[6] & 0xff) << 8 | (message[7] & 0xff);
        int messageHighest = (message[8] & 0xff) << 24 | (message[9] & 0xff) << 16 | (message[10] & 0xff) << 8 | (message[11] & 0xff);
        int messageJitter = (message[12] & 0xff) << 24 | (message[13] & 0xff) << 16 | (message[14] & 0xff) << 8 | (message[15] & 0xff);
        int messageLast = (message[16] & 0xff) << 24 | (message[17] & 0xff) << 16 | (message[18] & 0xff) << 8 | (message[19] & 0xff);
        int messageDelay = (message[20] & 0xff) << 24 | (message[21] & 0xff) << 16 | (message[22] & 0xff) << 8 | (message[23] & 0xff);
        assertEquals(24, message.length);
        assertEquals(ssrc, messageSsrc);
        assertEquals(fractionLost, messageFraction);
        assertEquals(packetsLost, messageLost);
        assertEquals(highestSequence, messageHighest);
        assertEquals(jitter, messageJitter);
        assertEquals(lastSenderReportTimestamp, messageLast);
        assertEquals(delay, messageDelay);
    }

    @Test
    public void testNegativePacketLostReportBlock() {
        int ssrc = 123;
        int fractionLost = 100;
        int packetsLost = -42;
        int highestSequence = 3300;
        int jitter = 33;
        int lastSenderReportTimestamp = 7744;
        int delay = 0;

        ReportBlock rp = new ReportBlock.Builder()
                .ssrc(ssrc)
                .fractionLost(fractionLost)
                .packetsLost(packetsLost)
                .highestSequence(highestSequence)
                .jitter(jitter)
                .lastSenderReportTimestamp(lastSenderReportTimestamp)
                .delay(delay)
                .build();

        byte[] message = rp.getMessage();
        int messageSsrc = (message[0] & 0xff) << 24 | (message[1] & 0xff) << 16 | (message[2] & 0xff) << 8 | (message[3] & 0xff);
        int messageFraction = message[4] & 0xff;
        int messageLost = (message[5] & 0xff) << 16 | (message[6] & 0xff) << 8 | (message[7] & 0xff);
        int messageHighest = (message[8] & 0xff) << 24 | (message[9] & 0xff) << 16 | (message[10] & 0xff) << 8 | (message[11] & 0xff);
        int messageJitter = (message[12] & 0xff) << 24 | (message[13] & 0xff) << 16 | (message[14] & 0xff) << 8 | (message[15] & 0xff);
        int messageLast = (message[16] & 0xff) << 24 | (message[17] & 0xff) << 16 | (message[18] & 0xff) << 8 | (message[19] & 0xff);
        int messageDelay = (message[20] & 0xff) << 24 | (message[21] & 0xff) << 16 | (message[22] & 0xff) << 8 | (message[23] & 0xff);
        assertEquals(24, message.length);
        assertEquals(ssrc, messageSsrc);
        assertEquals(0, messageFraction);
        assertEquals(16777174, messageLost);
        assertEquals(highestSequence, messageHighest);
        assertEquals(jitter, messageJitter);
        assertEquals(lastSenderReportTimestamp, messageLast);
        assertEquals(delay, messageDelay);
    }

    @Test
    public void testHighLostReportBlock() {
        int ssrc = 123;
        int fractionLost = 100;
        int packetsLost = 8400000;
        int highestSequence = 3300;
        int jitter = 33;
        int lastSenderReportTimestamp = 7744;
        int delay = 0;

        ReportBlock rp = new ReportBlock.Builder()
                .ssrc(ssrc)
                .fractionLost(fractionLost)
                .packetsLost(packetsLost)
                .highestSequence(highestSequence)
                .jitter(jitter)
                .lastSenderReportTimestamp(lastSenderReportTimestamp)
                .delay(delay)
                .build();

        byte[] message = rp.getMessage();
        int messageLost = (message[5] & 0xff) << 16 | (message[6] & 0xff) << 8 | (message[7] & 0xff);
        assertEquals(8388607, messageLost);
    }


    @Test
    public void testLowLostReportBlock() {
        int ssrc = 123;
        int fractionLost = 100;
        int packetsLost = -8400000;
        int highestSequence = 3300;
        int jitter = 33;
        int lastSenderReportTimestamp = 7744;
        int delay = 0;

        ReportBlock rp = new ReportBlock.Builder()
                .ssrc(ssrc)
                .fractionLost(fractionLost)
                .packetsLost(packetsLost)
                .highestSequence(highestSequence)
                .jitter(jitter)
                .lastSenderReportTimestamp(lastSenderReportTimestamp)
                .delay(delay)
                .build();

        byte[] message = rp.getMessage();
        int messageLost = (message[5] & 0xff) << 16 | (message[6] & 0xff) << 8 | (message[7] & 0xff);
        assertEquals(8388608, messageLost);
    }
}
