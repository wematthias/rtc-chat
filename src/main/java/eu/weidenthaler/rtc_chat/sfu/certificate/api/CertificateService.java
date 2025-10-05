package eu.weidenthaler.rtc_chat.sfu.certificate.api;

import java.math.BigInteger;

public interface CertificateService {
    GeneratedCertificate createSelfSigned(String certificateName, String domain, boolean isCA, BigInteger serialNumber);
}

