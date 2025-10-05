package eu.weidenthaler.rtc_chat.sfu.certificate.api;

import java.math.BigInteger;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.time.temporal.TemporalUnit;

public interface X509CertificateBuilder {
    X509Certificate build(String subjectName, String issuerName, String domain, PublicKey publicKey, PrivateKey privateKey, PrivateKey issuerPrivateKey, boolean isCA, BigInteger serialNumber, long validityAmount, TemporalUnit validityUnit);
}
