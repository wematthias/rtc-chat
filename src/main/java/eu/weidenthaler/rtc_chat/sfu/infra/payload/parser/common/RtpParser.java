package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.common.RtpPacket;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RtpParser {

    public RtpPacket parse(byte[] message, int offset) {
        int csrcCount = message[offset + 0] & 0b0000_1111;
        int marker = (message[offset + 1] & 0xff) >> 7;
        int pt = message[offset + 1] & 0b0111_1111;
        int sequenceNumber = (message[offset + 2] & 0xff) << 8 | (message[offset + 3] & 0xff);
        int timestamp = (message[offset + 4] & 0xff) << 24 | (message[offset + 5] & 0xff) << 16 |(message[offset + 6] & 0xff) << 8 | (message[offset + 7] & 0xff);
        int ssrc = (message[offset + 8] & 0xff) << 24 | (message[offset + 9] & 0xff) << 16 |(message[offset + 10] & 0xff) << 8 | (message[offset + 11] & 0xff);
        List<Integer> csrc = new ArrayList<>();
        for (int i = 0; i < csrcCount; i++) {
            csrc.add((message[offset + 12 + 4 * i] & 0xff) << 24 | (message[offset + 13 + 4 * i] & 0xff) << 16 |(message[offset + 14 + 4 * i] & 0xff) << 8 | (message[offset + 15 + 4 * i] & 0xff));
        }
        byte[] payload = Arrays.copyOfRange(message, offset + 12 + 4 * csrcCount, message.length);
        return new RtpPacket.Builder()
                .csrc(csrc)
                .marker(marker)
                .pt(pt)
                .sequenceNumber(sequenceNumber)
                .timestamp(timestamp)
                .ssrc(ssrc)
                .payload(payload)
                .build();
    }
}
