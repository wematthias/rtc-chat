package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.ReceiverReport;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.ReportBlock;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ReceiverReportTest {

    @Test
    public void testReceiverReportContent() {
        int reporter = 123;
        ReportBlock rp1 = mock(ReportBlock.class);
        ReportBlock rp2 = mock(ReportBlock.class);
        byte[] rp1Bytes = new byte[24];
        Arrays.fill(rp1Bytes, (byte) 0xbb);
        when(rp1.getMessage()).thenReturn(rp1Bytes);
        byte[] rp2Bytes = new byte[24];
        Arrays.fill(rp2Bytes, (byte) 0xbb);
        when(rp2.getMessage()).thenReturn(rp2Bytes);

        ReceiverReport rr = new ReceiverReport.Builder()
                .reporter(reporter)
                .reportBlock(List.of(rp1, rp2))
                .build();
        byte[] message = rr.getMessage();

        int version = (message[0] & 0xff) >> 6;
        int reportCount = (message[0] & 0b0001_1111);
        int payload = message[1] & 0xff;
        int messageLength = (message[2] & 0xff) << 8 | (message[3] & 0xff);
        int messageSsrc = (message[4] & 0xff) << 24 | (message[5] & 0xff) << 16 | (message[6] & 0xff) << 8 | (message[7] & 0xff);
        byte[] messageRp1 = Arrays.copyOfRange(message, 8, 32);
        byte[] messageRp2 = Arrays.copyOfRange(message, 32, 56);

        assertEquals(2, version);
        assertEquals(2, reportCount);
        assertEquals(201, payload);
        assertEquals(13, messageLength);
        assertEquals(reporter, messageSsrc);
        assertArrayEquals(rp1Bytes, messageRp1);
        assertArrayEquals(rp2Bytes, messageRp2);
    }
}
