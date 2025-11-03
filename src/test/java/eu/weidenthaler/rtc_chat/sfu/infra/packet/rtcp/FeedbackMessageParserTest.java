package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FeedbackMessageParserTest {

    @Test
    public void testFeedbackMessageParseNack() {
        int mediaSource = -123;
        int packetSender = -234;
        int packetId = 42;
        int bitmapLostPackets = 0x5;
        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .packetId(packetId)
                .bitmapLostPackets(bitmapLostPackets).build();
        byte[] packet = nackPacket.getMessage();

        FeedbackMessage feedbackMessage = FeedbackMessageParser.parse(packet, 0);

        assertInstanceOf(NackPacket.class, feedbackMessage);
    }

    @Test
    public void testFeedbackMessageParsePli() {
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] message = pliPacket.getMessage();

        FeedbackMessage feedbackMessage = FeedbackMessageParser.parse(message, 0);

        assertInstanceOf(PliPacket.class, feedbackMessage);
    }

    @Test
    public void testUnknownFeedbackMessage() {
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] message = pliPacket.getMessage();
        message[0] = 0x2;

        assertThrows(IllegalArgumentException.class, () -> FeedbackMessageParser.parse(message, 0));
    }
}
