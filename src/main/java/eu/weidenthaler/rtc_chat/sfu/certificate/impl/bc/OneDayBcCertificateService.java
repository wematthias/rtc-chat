package eu.weidenthaler.rtc_chat.sfu.certificate.impl.bc;

import eu.weidenthaler.rtc_chat.sfu.certificate.api.CertificateService;
import eu.weidenthaler.rtc_chat.sfu.certificate.api.GeneratedCertificate;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.factory.SelfSignedCertificateFactory;

import java.math.BigInteger;
import java.time.temporal.ChronoUnit;

public class OneDayBcCertificateService implements CertificateService {

    private final SelfSignedCertificateFactory factory;

    public OneDayBcCertificateService(SelfSignedCertificateFactory factory) {
        this.factory = factory;
    }

    @Override
    public GeneratedCertificate createSelfSigned(String certificateName, String domain, boolean isCA, BigInteger serialNumber) {
        return factory.createX509Certificate(certificateName, domain, null, isCA, serialNumber, 1L, ChronoUnit.DAYS);
    }
}

