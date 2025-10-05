package eu.weidenthaler.rtc_chat.sfu.utils;

import org.opentelecoms.javax.sdp.NistSdpFactory;

import javax.sdp.*;
import java.util.*;

public class SdpParse {
    public static SessionDescriptionProtocol parse(String sdp) throws SdpException {
        SdpFactory sdpFactory = new NistSdpFactory();
        SessionDescription sessionDescription = sdpFactory.createSessionDescription(sdp);

        SessionDescriptionProtocol.Builder sdpBuilder = new SessionDescriptionProtocol.Builder();
        Vector<Attribute> globalAttributes = sessionDescription.getAttributes(false);
        for (Attribute attribute : globalAttributes) {
            switch (attribute.getName().toLowerCase()) {
                case "group":
                    String[] bundle = attribute.getValue().split(" ");
                    if (!bundle[0].equalsIgnoreCase("bundle") || bundle.length < 2) continue;
                    List<String> group = Arrays.asList(bundle).subList(1, bundle.length);
                    sdpBuilder = sdpBuilder.addGroup(group);
                    break;
                case "fingerprint":
                    sdpBuilder = sdpBuilder.fingerprint(attribute.getValue().split(" ")[1]);
                    break;
                case "sendonly":
                case "recvonly":
                case "sendrecv":
                    sdpBuilder = sdpBuilder.direction(attribute.getName().toLowerCase());
                    break;
                case "ice-options":
                    String[] options = attribute.getValue().split(" ");
                    for (String option : options) {
                        sdpBuilder = sdpBuilder.addIceOption(option);
                    }
                    break;
            }
        }

        List<MediaStream> mediaStreams = new ArrayList<>();
        Vector<MediaDescription> mediaDescriptions = sessionDescription.getMediaDescriptions(false);
        for (MediaDescription mediaDescription : mediaDescriptions) {
            Vector<Attribute> attributes = mediaDescription.getAttributes(false);
            MediaStream.Builder builder = new MediaStream.Builder();
            Media media = mediaDescription.getMedia();
            builder = builder
                    .type(media.getMediaType())
                    .port(media.getMediaPort())
                    .protocol(media.getProtocol());

            Connection mediaConnection = mediaDescription.getConnection();
            builder = builder.connectionType(mediaConnection.getNetworkType());
            builder = builder.connectionProtocol(mediaConnection.getAddressType());
            builder = builder.connectionAddress(mediaConnection.getAddress());

            for (Attribute attribute : attributes) {
                builder = switch (attribute.getName().toLowerCase()) {
                    case "mid" -> builder.mediaId(attribute.getValue());
                    case "recvonly" -> builder.direction("recvonly");
                    case "sendonly" -> builder.direction("sendonly");
                    case "sendrecv" -> builder.direction("sendrecv");
                    case "rtcp-mux" -> builder.rtcpMux(true);
                    case "rtcp-rsize" -> builder.rtcpSize(true);
                    case "setup" -> builder.setup(attribute.getValue());
                    case "msid" -> builder.msid(attribute.getValue());
                    case "ice-ufrag" -> builder.iceUfrag(attribute.getValue());
                    case "ice-pwd" -> builder.icePwd(attribute.getValue());
                    case "fingerprint" -> builder.fingerprint(attribute.getValue());
                    case "candidate" -> builder.addCandidate(attribute.getValue());
                    default -> builder;
                };
            }
            for (Attribute attribute : attributes) {
                if (attribute.getName().equalsIgnoreCase("ice-option")) {
                    for (String option : attribute.getValue().split(" ")) {
                        builder = builder.addIceOption(option);
                    }
                } else if (attribute.getName().equalsIgnoreCase("rtcp")) {
                    String[] rtcpConfig = attribute.getValue().split(" ");
                    builder = builder.rtcpPort(Integer.parseInt(rtcpConfig[0]));
                    builder = builder.rtcpType(rtcpConfig[1]);
                    builder = builder.rtcpProtocol(rtcpConfig[2]);
                    builder = builder.rtcpAddress(rtcpConfig[3]);
                }
            }

            boolean ssrcFound = false;
            for (Attribute attribute : attributes) {
                if (ssrcFound) break;
                if (attribute.getName().equalsIgnoreCase("ssrc")) {
                    String[] ssrcAttribute = attribute.getValue().split(" ");
                    builder = builder.ssrc(ssrcAttribute[0]);
                    ssrcFound = true;
                }
            }

            Vector<String> formats = media.getMediaFormats(false);
            for (String format : formats) {
                MediaFormat.Builder formatBuilder = new MediaFormat.Builder()
                        .id(Integer.parseInt(format));
                        //.format(mediaDescription.getAttribute("rtpmap:" + Integer.parseInt(format)));
                for (Attribute attribute : attributes) {
                    if (attribute.getName().equals("rtpmap")) {
                        String[] rtpmap = attribute.getValue().split(" ");
                        if (rtpmap[0].equalsIgnoreCase(format)) {
                            formatBuilder = formatBuilder.format(rtpmap[1]);
                        }
                    } else if (attribute.getName().equals("rtcp-fb")) {
                        String[] rtcpfb = attribute.getValue().split(" ", 2);
                        if (rtcpfb[0].equalsIgnoreCase(format)) {
                            formatBuilder = formatBuilder.addFeedback(rtcpfb[1]);
                        }
                    } else if (attribute.getName().equals("fmtp")) {
                        String[] fmtp = attribute.getValue().split(" ", 2);
                        if (fmtp[0].equalsIgnoreCase(format)) {
                            String[] formatOptions = fmtp[1].split(";");
                            for (int i = 1; i < formatOptions.length; i++) {
                                String attributeValue = formatOptions[i];
                                String[] keyValue = attributeValue.split("=");
                                switch (keyValue[0].toLowerCase()) {
                                    case "apt":
                                        int aptId = Integer.parseInt(keyValue[1]);
                                        formatBuilder = formatBuilder.rtxFormatId(aptId);
                                        break;
                                    case "max-fr":
                                        int maxFr = Integer.parseInt(keyValue[1]);
                                        formatBuilder = formatBuilder.maxFr(maxFr);
                                        break;
                                    case "max-fs":
                                        int maxFs = Integer.parseInt(keyValue[1]);
                                        formatBuilder = formatBuilder.maxFr(maxFs);
                                        break;
                                }
                            }
                        }
                    }
                }
                builder = builder.addFormat(formatBuilder.build());
            }
            mediaStreams.add(builder.build());
        }
        for (MediaStream ms : mediaStreams) {
            sdpBuilder = sdpBuilder.addSteam(ms);
        }
        return sdpBuilder.build();
    }
}
