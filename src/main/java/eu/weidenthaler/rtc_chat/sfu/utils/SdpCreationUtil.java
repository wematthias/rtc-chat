package eu.weidenthaler.rtc_chat.sfu.utils;

import eu.weidenthaler.rtc_chat.sfu.valueobject.*;
import eu.weidenthaler.rtc_chat.sfu.infra.ice.ConnectionAgent;
import gov.nist.javax.sdp.fields.AttributeField;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.ice4j.TransportAddress;
import org.ice4j.ice.Candidate;
import org.ice4j.ice.Component;
import org.ice4j.ice.sdp.CandidateAttribute;
import org.opentelecoms.javax.sdp.NistSdpFactory;
import org.springframework.stereotype.Service;

import javax.sdp.*;
import javax.sdp.MediaDescription;
import java.util.Vector;

@Service
public class SdpCreationUtil {

    private final static Logger logger = LogManager.getLogger(SdpCreationUtil.class);

    private final static SdpFactory sdpFactory = new NistSdpFactory();

    private static Origin getOriginLine(TransportMetadata transportMetadata) throws SdpException {
        return sdpFactory.createOrigin("ice4j.org", transportMetadata.sdpSessionId(), transportMetadata.sdpSessionVersion(), "IN", "IP4", "127.0.0.1");
    }

    private static AttributeField toAttribute(String name) throws SdpException {
        AttributeField attributeField = new AttributeField();
        attributeField.setName(name);
        attributeField.setValueAllowNull(null);
        return attributeField;
    }

    private static AttributeField toAttribute(String name, String value) throws SdpException {
        AttributeField attributeField = new AttributeField();
        attributeField.setName(name);
        attributeField.setValue(value);
        return attributeField;
    }

    public static String createSdp(ConnectionAgent agent, TransportSpec transportSpec) {
        SessionDescription sessionDescription;

        try {
            sessionDescription = sdpFactory.createSessionDescription();
            String fingerprint = agent.getLocalFingerprint();
            sessionDescription.setAttribute("fingerprint", "SHA-256 " + fingerprint);
            // origin-line
            sessionDescription.setOrigin(getOriginLine(transportSpec.transportMetadata()));

            Vector<AttributeField> attributes = sessionDescription.getAttributes(true);
            attributes.add(toAttribute("fingerprint", "SHA-256 " + fingerprint));
            attributes.add(toAttribute("setup", "passive"));

            sessionDescription.setAttributes(attributes);
            Vector<Attribute> sessionAttributes = sessionDescription.getAttributes(true);
            sessionAttributes.add(toAttribute("ice-ufrag", agent.getLocalUfrag()));
            sessionAttributes.add(toAttribute("ice-pwd", agent.getLocalPassword()));

            sessionAttributes.add(toAttribute("group", transportSpec.bundleGroup().toString()));
            sessionAttributes.add(toAttribute("msid-semantic", " WMS *"));

            Vector<MediaDescription> mediaDescriptions = new Vector<>(transportSpec.components().size());

            for (LocalComponentSpec localComponentSpec : transportSpec.components()) {
                MediaDescription mLine = sdpFactory.createMediaDescription(
                        "video", 0, //default port comes later
                        1, "UDP/TLS/RTP/SAVPF", localComponentSpec.offeredCodecs().stream().mapToInt(CodecFormat::payloadType).toArray());

                mLine.setAttribute("mid", localComponentSpec.localMid());
                Vector<AttributeField> mLineAttributes = mLine.getAttributes(true);

                Component component = agent.getStream().getComponents().getFirst();
                for (Candidate<?> candidate : component.getLocalCandidates()) {
                    mLineAttributes.add(new CandidateAttribute(candidate));
                }
                //set the default candidate
                TransportAddress defaultAddress = component.getDefaultCandidate().getTransportAddress();
                mLine.getMedia().setMediaPort(defaultAddress.getPort());
                String addressFamily = defaultAddress.isIPv6() ? Connection.IP6 : Connection.IP4;
                mLine.setConnection(sdpFactory.createConnection("IN", addressFamily, defaultAddress.getHostAddress()));


                for (CodecFormat offeredCodec : localComponentSpec.offeredCodecs()) {
                    mLineAttributes.add(toAttribute("rtpmap", offeredCodec.payloadType() + " " + offeredCodec.codecString()));
                }
                mLineAttributes.add(toAttribute("rtcp-mux"));
                mLineAttributes.add(toAttribute(localComponentSpec.direction().equals(ComponentDirection.SEND) ? "sendonly" : "recvonly"));
                if (localComponentSpec.direction().equals(ComponentDirection.SEND)) {
                    if (localComponentSpec.localSsrc().isEmpty()) throw new IllegalStateException("No local ssrc for sendonly stream");
                    mLineAttributes.add(toAttribute("ssrc", Integer.toUnsignedString(localComponentSpec.localSsrc().get()) + "  msid:" + localComponentSpec.msid() + " "));
                }

                mLine.setAttributes(mLineAttributes);
                mediaDescriptions.add(mLine);
            }

            sessionDescription.setMediaDescriptions(mediaDescriptions);
        } catch (SdpException e) {
            throw new IllegalStateException(e);
        }
        return sessionDescription.toString();
    }
}
