package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.FeedbackMessage;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.NackPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.PliPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.FeedbackMessageParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.NackParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.PliParser;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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

        FeedbackMessageParser parser = new FeedbackMessageParser(List.of(new NackParser(), new PliParser()));
        FeedbackMessage feedbackMessage = parser.parse(packet, 0).packet();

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

        FeedbackMessageParser parser = new FeedbackMessageParser(List.of(new NackParser(), new PliParser()));
        ParseResult<FeedbackMessage> result = parser.parse(message, 0);
        FeedbackMessage feedbackMessage = result.packet();

        assertInstanceOf(PliPacket.class, feedbackMessage);
        assertEquals(12, result.nextOffset());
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

        FeedbackMessageParser parser = new FeedbackMessageParser(List.of(new NackParser(), new PliParser()));
        assertThrows(IllegalArgumentException.class, () -> parser.parse(message, 0));
    }

    @Test
    public void testUnknownParserFeedbackMessage() {
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] message = pliPacket.getMessage();
        message[0] = 0x2;

        FeedbackMessageParser parser = new FeedbackMessageParser(new ArrayList<>());
        assertFalse(parser.canParse(message, 0));
    }


    @Test
    public void testWrongParserFeedbackMessage() {
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] message = pliPacket.getMessage();
        message[0] = 0x2;

        FeedbackMessageParser parser = new FeedbackMessageParser(List.of(new NackParser()));
        assertFalse(parser.canParse(message, 0));
    }
}
