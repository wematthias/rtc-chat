package eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.common;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RtpPacketTest {

    @Test
    public void testBuildRtpPacket() {
        int pt = 96;
        int timestamp = 45566;
        int ssrc = 123;
        int sequenceNumber = 10;
        int marker = 0;
        List<Integer> csrc = List.of(234, 345);
        byte[] payload = new byte[3];

        RtpPacket packet = new RtpPacket.Builder()
                .marker(marker)
                .pt(pt)
                .timestamp(timestamp)
                .ssrc(ssrc)
                .csrc(csrc)
                .sequenceNumber(sequenceNumber)
                .payload(payload)
                .build();

        assertEquals(marker, packet.getMarker());
        assertEquals(pt, packet.getPt());
        assertEquals(timestamp, packet.getTimestamp());
        assertEquals(ssrc, packet.getSsrc());
        assertEquals(csrc, packet.getCsrc());
        assertEquals(sequenceNumber, packet.getSequenceNumber());
        assertEquals(payload, packet.getPayload());
    }

    @Test
    public void testBuildRtpCopyPayload() {
        int pt = 96;
        int timestamp = 45566;
        int ssrc = 123;
        int sequenceNumber = 10;
        int marker = 0;
        List<Integer> csrc = List.of(234, 345);
        byte[] payload = new byte[3];

        RtpPacket packet = new RtpPacket.Builder()
                .marker(marker)
                .pt(pt)
                .timestamp(timestamp)
                .ssrc(ssrc)
                .csrc(csrc)
                .sequenceNumber(sequenceNumber)
                .payloadCopy(payload)
                .build();

        assertEquals(marker, packet.getMarker());
        assertEquals(pt, packet.getPt());
        assertEquals(timestamp, packet.getTimestamp());
        assertEquals(ssrc, packet.getSsrc());
        assertEquals(csrc, packet.getCsrc());
        assertEquals(sequenceNumber, packet.getSequenceNumber());
        assertNotEquals(payload, packet.getPayload());
        assertArrayEquals(payload, packet.getPayload());
    }

    @Test
    public void testBuildRtpCopyNullPayload() {
        int pt = 96;
        int timestamp = 45566;
        int ssrc = 123;
        int sequenceNumber = 10;
        int marker = 0;
        List<Integer> csrc = List.of(234, 345);

        RtpPacket packet = new RtpPacket.Builder()
                .marker(marker)
                .pt(pt)
                .timestamp(timestamp)
                .ssrc(ssrc)
                .csrc(csrc)
                .sequenceNumber(sequenceNumber)
                .payloadCopy(null)
                .build();

        assertEquals(marker, packet.getMarker());
        assertEquals(pt, packet.getPt());
        assertEquals(timestamp, packet.getTimestamp());
        assertEquals(ssrc, packet.getSsrc());
        assertEquals(csrc, packet.getCsrc());
        assertEquals(sequenceNumber, packet.getSequenceNumber());
        assertNull(packet.getPayload());
    }

    @Test
    public void testRtpContent() {
        int pt = 96;
        int timestamp = 45566;
        int ssrc = 123;
        int sequenceNumber = 10;
        int marker = 0;
        List<Integer> csrc = List.of(234, 345);
        byte[] payload = new byte[3];

        RtpPacket packet = new RtpPacket.Builder()
                .marker(marker)
                .pt(pt)
                .timestamp(timestamp)
                .ssrc(ssrc)
                .csrc(csrc)
                .sequenceNumber(sequenceNumber)
                .payloadCopy(payload)
                .build();

        byte[] message = packet.getMessage();

        int messageVersion = (message[0] & 0xff) >> 6;
        int messagePadding = (message[0] & 0b0010_0000) >> 5;
        int messageExt = (message[0] & 0b0001_0000) >> 4;
        int messageCc = message[0] & 0b0000_1111;
        int messageMarker = (message[1] & 0xff) >> 7;
        int messagePt = message[1] & 0b0111_1111;
        int messageSeq = (message[2] & 0xff) << 8 | (message[3] & 0xff);
        int messageTimestamp = (message[4] & 0xff) << 24 | (message[5] & 0xff) << 16 |(message[6] & 0xff) << 8 | (message[7] & 0xff);
        int messageSsrc = (message[8] & 0xff) << 24 | (message[9] & 0xff) << 16 |(message[10] & 0xff) << 8 | (message[11] & 0xff);
        List<Integer> messageCsrc = new ArrayList<>();
        for (int i = 0; i < messageCc; i++) {
            messageCsrc.add((message[12 + 4 * i] & 0xff) << 24 | (message[13 + 4 * i] & 0xff) << 16 |(message[14 + 4 * i] & 0xff) << 8 | (message[15 + 4 * i] & 0xff));
        }
        byte[] messageContent = Arrays.copyOfRange(message, 12 + 4 * messageCc, message.length);
        assertEquals(2, messageVersion);
        assertEquals(0, messagePadding);
        assertEquals(0, messageExt);
        assertEquals(csrc.size(), messageCc);
        assertEquals(marker, messageMarker);
        assertEquals(pt, messagePt);
        assertEquals(sequenceNumber, messageSeq);
        assertEquals(timestamp, messageTimestamp);
        assertEquals(ssrc, messageSsrc);
        assertEquals(csrc, messageCsrc);
        assertArrayEquals(payload, messageContent);
    }
}
