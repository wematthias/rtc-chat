package eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.bye.ByePacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.common.RtcpPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.PliPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.bye.ByeParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.CompoundRtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.RtcpParserDispatcher;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.NackParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.PliParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CompoundRtcpParserTest {

    @Test
    public void testCanParseCompound() {
        List<Integer> ssrc = List.of(234, -123);
        String reason = "Pfia di!";
        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .reason(reason)
                .build();
        byte[] bye = byePacket.getMessage();
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] pli = pliPacket.getMessage();

        byte[] message = new byte[bye.length + pli.length];
        System.arraycopy(bye, 0, message, 0, bye.length);
        System.arraycopy(pli, 0, message, bye.length, pli.length);

        RtcpParserDispatcher dispatcher = new RtcpParserDispatcher(List.of(new ByeParser()));
        CompoundRtcpParser parser = new CompoundRtcpParser(dispatcher);
        assertTrue(parser.canParse(message, 0));
    }

    @Test
    public void testCannotParseCompound() {
        List<Integer> ssrc = List.of(234, -123);
        String reason = "Pfia di!";
        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .reason(reason)
                .build();
        byte[] bye = byePacket.getMessage();
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] pli = pliPacket.getMessage();

        byte[] message = new byte[bye.length + pli.length];
        System.arraycopy(bye, 0, message, 0, bye.length);
        System.arraycopy(pli, 0, message, bye.length, pli.length);

        RtcpParser<?> nackParser = new NackParser();
        RtcpParserDispatcher dispatcher = new RtcpParserDispatcher(List.of(nackParser));
        CompoundRtcpParser parser = new CompoundRtcpParser(dispatcher);
        assertFalse(parser.canParse(message, 0));
    }

    @Test
    public void testParseCompound() {
        List<Integer> ssrc = List.of(234, -123);
        String reason = "Pfia di!";
        ByePacket byePacket = new ByePacket.Builder()
                .ssrc(ssrc)
                .reason(reason)
                .build();
        byte[] bye = byePacket.getMessage();
        int mediaSource = 123;
        int packetSender = 234;
        PliPacket pliPacket = new PliPacket.Builder()
                .mediaSource(mediaSource)
                .packetSender(packetSender)
                .build();
        byte[] pli = pliPacket.getMessage();

        byte[] message = new byte[bye.length + pli.length];
        System.arraycopy(bye, 0, message, 0, bye.length);
        System.arraycopy(pli, 0, message, bye.length, pli.length);

        RtcpParser<?> nackParser = new NackParser();
        RtcpParser<?> pliParser = new PliParser();
        RtcpParser<?> byeParser = new ByeParser();
        RtcpParserDispatcher dispatcher = new RtcpParserDispatcher(List.of(nackParser, pliParser, byeParser));
        CompoundRtcpParser parser = new CompoundRtcpParser(dispatcher);

        List<RtcpPacket> packets = parser.parse(message, 0);

        assertTrue(parser.canParse(message, 0));
        assertInstanceOf(ByePacket.class, packets.get(0));
        assertInstanceOf(PliPacket.class, packets.get(1));
    }
}
