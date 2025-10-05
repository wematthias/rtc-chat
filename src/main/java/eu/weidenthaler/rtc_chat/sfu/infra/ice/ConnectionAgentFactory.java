package eu.weidenthaler.rtc_chat.sfu.infra.ice;

import eu.weidenthaler.rtc_chat.sfu.certificate.api.CertificateService;
import eu.weidenthaler.rtc_chat.sfu.certificate.api.GeneratedCertificate;
import org.ice4j.Transport;
import org.ice4j.TransportAddress;
import org.ice4j.ice.Agent;
import org.ice4j.ice.NominationStrategy;
import org.ice4j.ice.harvest.StunCandidateHarvester;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

@Component
public class ConnectionAgentFactory {
    @Value("${stun.enabled}")
    private boolean stunEnabled;

    @Value("${certificate.domain.name")
    private String certificateDomain;

    private final CertificateService oneDayBcCertificateService;
    private final SecureRandom random = new SecureRandom();

    public ConnectionAgentFactory(CertificateService oneDayBcCertificateService) {
        this.oneDayBcCertificateService = oneDayBcCertificateService;
    }

    public ConnectionAgent create(String certificateNameSuffix) {
        Agent agent = new Agent();

        // Take first successful pair
        // TODO which side should be controlling?
        agent.setControlling(false);
        agent.setNominationStrategy(NominationStrategy.NOMINATE_FIRST_VALID);

        if (stunEnabled) {
            // TODO put into application level config
            List<StunServer> stunServers = new ArrayList<>();
            stunServers.add(new StunServer("stun.l.google.com", 19302));
            stunServers.add(new StunServer("stun.hitv.com", 3478));
            boolean foundWorkingStunServer = false;
            for (StunServer server : stunServers) {
                try {
                    TransportAddress ta = new TransportAddress(
                            InetAddress.getByName(server.host),
                            server.port,
                            Transport.UDP);
                    agent.addCandidateHarvester(new StunCandidateHarvester(ta));
                    foundWorkingStunServer = true;
                } catch (UnknownHostException _) {
                }
            }
            if (!foundWorkingStunServer) {
                throw new IllegalStateException("No working stun server found.");
            }
        }

        ConnectionAgent connAgent = new ConnectionAgent(agent);
        byte[] randomBytes = new byte[64];
        random.nextBytes(randomBytes);
        BigInteger serialNumber = new BigInteger(randomBytes);
        GeneratedCertificate certificate = oneDayBcCertificateService.createSelfSigned("certificate-" + certificateNameSuffix, certificateDomain, false, serialNumber);
        connAgent.setCertificate(certificate);
        return connAgent;
    }

    private static class StunServer {
        String host;
        int port;

        StunServer(String host, int port) {
            this.host = host;
            this.port = port;
        }
    }
}
