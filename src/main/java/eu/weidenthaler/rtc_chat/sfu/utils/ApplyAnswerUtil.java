package eu.weidenthaler.rtc_chat.sfu.utils;

import eu.weidenthaler.rtc_chat.sfu.infra.ice.ConnectionAgent;
import org.ice4j.Transport;
import org.ice4j.TransportAddress;
import org.ice4j.ice.Candidate;
import org.ice4j.ice.Component;
import org.ice4j.ice.IceMediaStream;

public class ApplyAnswerUtil {
    public static void applyAnswer(SessionDescriptionProtocol answer, ConnectionAgent connectionAgent) {

        IceMediaStream defaultStream = connectionAgent.getStream();
        MediaStream firstStream = answer.getStreams().getFirst();
        defaultStream.setRemoteUfrag(firstStream.getIceUfrag());
        defaultStream.setRemotePassword(firstStream.getIcePwd());
        for (String candidate : firstStream.getCandidates()) {
            SdpUtils.parseCandidate(candidate, defaultStream);
        }

        // RTP
        TransportAddress defaultRtpAddress = new TransportAddress(firstStream.getConnectionAddress(), firstStream.getPort(), Transport.UDP);
        Component rtpComponent = defaultStream.getComponent(Component.RTP);
        Candidate<?> defaultRtpCandidate = rtpComponent.findRemoteCandidate(defaultRtpAddress);
        rtpComponent.setDefaultRemoteCandidate(defaultRtpCandidate);

        //// RTCP
        //Component rtcpComponent = defaultStream.getComponent(Component.RTCP);
        //if (rtcpComponent != null) {
        //    // always mux if supported
        //    TransportAddress defaultRtcpAddress;
        //    if (firstStream.isRtcpMux()) {
        //        defaultRtcpAddress = defaultRtpAddress;
        //    } else {
        //        defaultRtcpAddress = new TransportAddress(firstStream.getRtcpAddress(), firstStream.getRtcpPort(), Transport.UDP);
        //    }
        //    Candidate<?> defaultRtcpCandidate = rtcpComponent.findRemoteCandidate(defaultRtcpAddress);
        //    rtcpComponent.setDefaultRemoteCandidate(defaultRtcpCandidate);
        //}
    }
}
