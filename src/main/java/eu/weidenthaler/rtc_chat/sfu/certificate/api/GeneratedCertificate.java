package eu.weidenthaler.rtc_chat.sfu.certificate.api;

import java.security.PrivateKey;
import java.security.cert.Certificate;

public interface GeneratedCertificate {
    Certificate getCertificate();
    PrivateKey getPrivateKey();
    String getHexFingerprint();
}
