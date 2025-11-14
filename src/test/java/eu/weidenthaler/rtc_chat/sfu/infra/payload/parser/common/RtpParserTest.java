package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.common.RtpPacket;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class RtpParserTest {

    @Test
    public void testRtpParsingContent() {
        int pt = 96;
        int timestamp = 45566;
        int ssrc = 123;
        int sequenceNumber = 10;
        int marker = 0;
        List<Integer> csrc = List.of(234, 345);
        byte[] payload = new byte[3];
        RtpPacket originalPacket = new RtpPacket.Builder()
                .marker(marker)
                .pt(pt)
                .timestamp(timestamp)
                .ssrc(ssrc)
                .csrc(csrc)
                .sequenceNumber(sequenceNumber)
                .payloadCopy(payload)
                .build();
        byte[] message = originalPacket.getMessage();

        RtpParser parser = new RtpParser();
        RtpPacket packet = parser.parse(message, 0);

        assertEquals(marker, packet.getMarker());
        assertEquals(pt, packet.getPt());
        assertEquals(sequenceNumber, packet.getSequenceNumber());
        assertEquals(timestamp, packet.getTimestamp());
        assertEquals(ssrc, packet.getSsrc());
        assertEquals(csrc, packet.getCsrc());
        assertArrayEquals(payload, packet.getPayload());
    }
}
