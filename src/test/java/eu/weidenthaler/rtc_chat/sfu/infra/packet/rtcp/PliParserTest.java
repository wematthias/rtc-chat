package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PliParserTest {

    @Test
    public void testPliParser() {
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] message = pliPacket.getMessage();

        PliPacket pli = PliParser.parse(message, 0);

        assertEquals(mediaSource, pli.getMediaSource());
        assertEquals(packetSender, pli.getPacketSender());
    }
}
