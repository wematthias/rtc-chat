package eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.common;

import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.packet.feedback.NackPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.ParseResult;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.common.RtcpParserDispatcher;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback.FeedbackMessageParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.feedback.NackParser;
import eu.weidenthaler.rtc_chat.sfu.infra.packet.rtcp.parser.report.SenderReportParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RtcpParserDispatcherTest {

    class StubParserTrue implements RtcpParser<RtcpPacket> {
        public boolean canParse(byte[] message, int offset) { return true; }
        public ParseResult<RtcpPacket> parse(byte[] message, int offset) { return null; }
    }

    class StubParserFalse implements RtcpParser<RtcpPacket> {
        public boolean canParse(byte[] message, int offset) { return false; }
        public ParseResult<RtcpPacket> parse(byte[] message, int offset) { return null; }
    }

    @Test
    public void canParseReturnsTrueIfAnyParserSupportsIt() {
        RtcpParserDispatcher parser = new RtcpParserDispatcher(
                List.of(new StubParserFalse(), new StubParserTrue())
        );

        assertTrue(parser.canParse(new byte[0], 0));
    }

    @Test
    public void canParseReturnsFalseIfNoParserSupportsIt() {
        RtcpParserDispatcher parser = new RtcpParserDispatcher(
                List.of(new StubParserFalse())
        );

        assertFalse(parser.canParse(new byte[0], 0));
    }

    @Test
    public void testCanParseNackPacket() {
        FeedbackMessageParser feedbackParser =
                new FeedbackMessageParser(List.of(new NackParser()));

        RtcpParserDispatcher parser =
                new RtcpParserDispatcher(List.of(feedbackParser));

        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(123)
                .packetSender(234)
                .packetId(42)
                .bitmapLostPackets(0x5)
                .build();

        byte[] nackMessage = nackPacket.getMessage();

        assertTrue(parser.canParse(nackMessage, 0));
        assertFalse(parser.canParse(nackMessage, 1));
    }


    @Test
    public void testParseNackPacket() {
        FeedbackMessageParser feedbackParser =
                new FeedbackMessageParser(List.of(new NackParser()));

        RtcpParserDispatcher parser =
                new RtcpParserDispatcher(List.of(new SenderReportParser(), feedbackParser));

        int source = 123;
        int sender = 234;
        int id = 42;
        int lost = 0x5;
        NackPacket nackPacket = new NackPacket.Builder()
                .mediaSource(source)
                .packetSender(sender)
                .packetId(id)
                .bitmapLostPackets(lost)
                .build();

        byte[] nackMessage = nackPacket.getMessage();

        RtcpPacket packet = parser.parse(nackMessage, 0).packet();
        assertInstanceOf(NackPacket.class, packet);
        assertThrows(IllegalArgumentException.class, () -> parser.parse(nackMessage, 1));
    }
}
