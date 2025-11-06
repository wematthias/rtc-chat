package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import org.junit.jupiter.api.Test;

public class SenderReportTest {

    @Test
    public void testCreateSenderReport() {
        int sender = 123;
        int timestampMSW = 234;
        int timestampLSW = 456;
        int rtpTimestamp = 678;
        int senderPacketCount = 5;
        int senderOctetCount = 50;
        SenderReport sr = new SenderReport.Builder()
                .sender(sender)
                .timestampMSW(timestampMSW)
                .timestampLSW(timestampLSW)
                .rtpTimestamp(rtpTimestamp)
                .senderPacketCount(senderPacketCount)
                .senderOctetCount(senderOctetCount)
                .build();

        byte[] message = sr.getMessage();
        int messageSsrc = (message[0] & 0xff) << 24 | (message[1] & 0xff) << 16 | (message[2] & 0xff) << 8 | (message[3] & 0xff);
    }
}
