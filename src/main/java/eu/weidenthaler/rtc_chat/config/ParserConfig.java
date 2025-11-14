package eu.weidenthaler.rtc_chat.config;

import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.common.RtcpPacket;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.packet.feedback.FeedbackMessage;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.bye.ByeParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.CompoundRtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.RtcpParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.common.RtcpParserDispatcher;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.FeedbackMessageParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.FeedbackParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.NackParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.feedback.PliParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.report.ReceiverReportParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.report.SenderReportParser;
import eu.weidenthaler.rtc_chat.sfu.infra.payload.parser.sdes.SdesParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ParserConfig {

    @Bean
    public FeedbackParser<? extends FeedbackMessage> nackParser() { return new NackParser(); }

    @Bean
    public FeedbackParser<? extends FeedbackMessage> pliParser() { return new PliParser(); }

    @Bean
    public FeedbackMessageParser feedbackMessageParser(List<FeedbackParser<? extends FeedbackMessage>> feedbackParsers) {
        return new FeedbackMessageParser(feedbackParsers);
    }

    @Bean
    public RtcpParser<? extends RtcpPacket> byeParser() { return new ByeParser(); };

    @Bean
    public RtcpParser<? extends RtcpPacket> receiverReportParser() { return new ReceiverReportParser(); };

    @Bean
    public RtcpParser<? extends RtcpPacket> senderReportParser() { return new SenderReportParser(); };

    @Bean
    public RtcpParser<? extends RtcpPacket> sdesParser() { return new SdesParser(); };

    @Bean
    public RtcpParserDispatcher rtcpParserDispatcher(List<RtcpParser<? extends RtcpPacket>> parsers) {
        return new RtcpParserDispatcher(parsers);
    }

    @Bean
    public CompoundRtcpParser rtcpParser(RtcpParserDispatcher rtcpParserDispatcher) {
        return new CompoundRtcpParser(rtcpParserDispatcher);
    }
}
