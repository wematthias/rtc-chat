package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.ReportBlock;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.SenderInfo;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.SenderReport;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SenderReportTest {

    @Test
    public void testSenderReportContent() {
        int sender = 123;
        SenderInfo si = mock(SenderInfo.class);
        ReportBlock rp1 = mock(ReportBlock.class);
        ReportBlock rp2 = mock(ReportBlock.class);
        byte[] siBytes = new byte[20];
        Arrays.fill(siBytes, (byte) 0xaa);
        when(si.getMessage()).thenReturn(siBytes);
        byte[] rp1Bytes = new byte[24];
        Arrays.fill(rp1Bytes, (byte) 0xbb);
        when(rp1.getMessage()).thenReturn(rp1Bytes);
        byte[] rp2Bytes = new byte[24];
        Arrays.fill(rp2Bytes, (byte) 0xcc);
        when(rp2.getMessage()).thenReturn(rp2Bytes);
        SenderReport sr = new SenderReport.Builder()
                .sender(sender)
                .senderInfo(si)
                .reportBlock(List.of(rp1, rp2))
                .build();

        byte[] message = sr.getMessage();
        int version = (message[0] & 0xff) >> 6;
        int reportCount = (message[0] & 0b0001_1111);
        int messageLength = (message[2] & 0xff) << 8 | (message[3] & 0xff);
        int messageSsrc = (message[4] & 0xff) << 24 | (message[5] & 0xff) << 16 | (message[6] & 0xff) << 8 | (message[7] & 0xff);
        byte[] messageSenderInfo = Arrays.copyOfRange(message, 8, 28);
        byte[] messageRp1 = Arrays.copyOfRange(message, 28, 52);
        byte[] messageRp2 = Arrays.copyOfRange(message, 52, 76);
        assertEquals(2, version);
        assertEquals(2, reportCount);
        assertEquals(200, message[1] & 0xff);
        assertEquals(18, messageLength);
        assertEquals(sender, messageSsrc);
        assertArrayEquals(siBytes, messageSenderInfo);
        assertArrayEquals(rp1Bytes, messageRp1);
        assertArrayEquals(rp2Bytes, messageRp2);
    }
}
