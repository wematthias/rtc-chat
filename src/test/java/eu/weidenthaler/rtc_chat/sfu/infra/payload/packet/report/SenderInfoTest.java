package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.report.SenderInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SenderInfoTest {

    @Test
    public void testSenderInfoContent() {
        int timestampMsw = 13;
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
        byte[] message = si.getMessage();

        int messageTsMsw = (message[0] & 0xff) << 24 | (message[1] & 0xff) << 16 | (message[2] & 0xff) << 8 | (message[3] & 0xff);
        int messageTsLsw = (message[4] & 0xff) << 24 | (message[5] & 0xff) << 16 | (message[6] & 0xff) << 8 | (message[7] & 0xff);
        int messageRtpTs = (message[8] & 0xff) << 24 | (message[9] & 0xff) << 16 | (message[10] & 0xff) << 8 | (message[11] & 0xff);
        int messagePacketCount = (message[12] & 0xff) << 24 | (message[13] & 0xff) << 16 | (message[14] & 0xff) << 8 | (message[15] & 0xff);
        int messageOctetCount = (message[16] & 0xff) << 24 | (message[17] & 0xff) << 16 | (message[18] & 0xff) << 8 | (message[19] & 0xff);
        assertEquals(timestampMsw, messageTsMsw);
        assertEquals(timestampLsw, messageTsLsw);
        assertEquals(rtpTimestamp, messageRtpTs);
        assertEquals(packetCount, messagePacketCount);
        assertEquals(octetCount, messageOctetCount);
    }
}
