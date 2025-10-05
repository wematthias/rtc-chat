package eu.weidenthaler.rtc_chat.sfu.infra.ice;

import eu.weidenthaler.rtc_chat.sfu.certificate.api.GeneratedCertificate;
import lombok.Setter;
import org.ice4j.TransportAddress;
import org.ice4j.ice.Agent;
import org.ice4j.ice.CandidatePair;
import org.ice4j.ice.Component;
import org.ice4j.ice.IceMediaStream;

import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.net.DatagramSocket;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.util.Optional;

public class ConnectionAgent {
    private final Agent agent;
    @Setter
    private GeneratedCertificate certificate;
    private static final String defaultStreamName = "default";

    public ConnectionAgent(Agent agent) {
        this.agent = agent;
    }

    public String getLocalUfrag() {
        return agent.getLocalUfrag();
    }

    public String getLocalPassword() {
        return agent.getLocalPassword();
    }

    public String getLocalFingerprint() {
        return certificate.getHexFingerprint();
    }

    public void setupStream(int port, int portCount) {
        IceMediaStream stream = agent.createMediaStream(defaultStreamName);
        try {
            agent.createComponent(stream, port, port, port + (portCount - 1));
        } catch (
                IOException e) {
            throw new RuntimeException(e);
        }
    }

    public IceMediaStream getStream() {
        return agent.getStream(defaultStreamName);
    }

    public void startConnectiviyEstablishment() {
        agent.startConnectivityEstablishment();
    }

    public void addStateChangeListener(PropertyChangeListener listener) {
        agent.addStateChangeListener(listener);
    }

    public Optional<TransportAddress> getRtpPairRemoteAddress() {
        IceMediaStream stream = getStream();
        if (stream == null) return Optional.empty();
        Component rtpComponent = stream.getComponent(Component.RTP);
        if (rtpComponent == null) return Optional.empty();
        CandidatePair rtpPair = rtpComponent.getSelectedPair();
        return Optional.of(rtpPair.getRemoteCandidate().getTransportAddress());
    }

    public Optional<DatagramSocket> getRtpSocket() {
        IceMediaStream stream = getStream();
        if (stream == null) return Optional.empty();
        Component rtpComponent = stream.getComponent(Component.RTP);
        if (rtpComponent == null) return Optional.empty();
        return Optional.of(rtpComponent.getComponentSocket());
    }

    // TODO make thread-safe
    public Certificate getCertificate() {
        return certificate.getCertificate();
    }

    public PrivateKey getPrivateKey() {
        return certificate.getPrivateKey();
    }
}
