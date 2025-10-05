package eu.weidenthaler.rtc_chat.sfu.infra.dtls;

import eu.weidenthaler.rtc_chat.sfu.infra.ice.AgentRepository;
import eu.weidenthaler.rtc_chat.sfu.infra.ice.ConnectionAgent;
import eu.weidenthaler.rtc_chat.sfu.service.DtlsHandshake;
import eu.weidenthaler.rtc_chat.sfu.infra.srtp.AeadAes128GcmProfile;
import eu.weidenthaler.rtc_chat.sfu.infra.srtp.SrtpKey;
import eu.weidenthaler.rtc_chat.sfu.infra.srtp.SrtpProfile;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;
import org.bouncycastle.tls.DTLSServerProtocol;
import org.bouncycastle.tls.DatagramTransport;
import org.bouncycastle.tls.UDPTransport;
import org.bouncycastle.tls.crypto.TlsCrypto;
import org.bouncycastle.tls.crypto.impl.bc.BcTlsCrypto;
import org.ice4j.TransportAddress;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DtlsHandshakeImpl implements DtlsHandshake {

    private final AgentRepository agentRepository;

    public DtlsHandshakeImpl(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    @Override
    public Optional<DtlsHandshakeResult> performHandshake(TransportId transportId) {
        Optional<ConnectionAgent> optionalAgent = agentRepository.findById(transportId);
        if (optionalAgent.isEmpty()) return Optional.empty();
        ConnectionAgent agent = optionalAgent.get();

        Optional<TransportAddress> remoteAddress = agent.getRtpPairRemoteAddress();
        if (remoteAddress.isEmpty()) return Optional.empty();
        InetAddress rtpHostname = remoteAddress.get().getAddress();
        int rtpPort = remoteAddress.get().getPort();
        Optional<DatagramSocket> rtpSocket = agent.getRtpSocket();
        if (rtpSocket.isEmpty()) return Optional.empty();
        rtpSocket.get().connect(rtpHostname, rtpPort);
        InetSocketAddress address = new InetSocketAddress(rtpHostname, rtpPort);
        Certificate localCertificate = agent.getCertificate();
        PrivateKey privateKey = agent.getPrivateKey();
        try {
            return Optional.ofNullable(performHandshake(rtpSocket.get(), address, localCertificate, null, privateKey));
        } catch (DtlsHandshakeException e) {
            throw new RuntimeException(e);
        }
    }

    public DtlsHandshakeResult performHandshake(
            DatagramSocket socket,
            InetSocketAddress remoteAddress,
            Certificate localCertificate,
            String remoteFingerprint,
            PrivateKey privateKey) throws DtlsHandshakeException {

        DatagramTransport udpTransport;
        try {
            udpTransport = new UDPTransport(socket, remoteAddress.getPort());
        } catch (IOException e) {
            throw new IllegalStateException("Initializing a new UDPTransport failed: " + e);
        }

        List<SrtpProfile> supportedProfiles = new ArrayList<>();
        supportedProfiles.add(new AeadAes128GcmProfile());
        TlsCrypto crypto = new BcTlsCrypto(new SecureRandom());
        CustomDtlsServer tlsServer = new CustomDtlsServer(crypto, localCertificate, privateKey, supportedProfiles);
        DTLSServerProtocol protocol = new DTLSServerProtocol();
        try {
            protocol.accept(tlsServer, udpTransport);
        } catch (IOException e) {
            throw new DtlsHandshakeException("Dtls handshake failed: ", e);
        }

        SrtpProfile profile = tlsServer.getProfile();
        SrtpKey srtpKey = tlsServer.getSrtpKey();
        return new DtlsHandshakeResult(socket, srtpKey, profile);
    }
}
