package eu.weidenthaler.rtc_chat.sfu.certificate.api;

import eu.weidenthaler.rtc_chat.sfu.certificate.impl.x509.GeneratedX509Certificate;

import java.math.BigInteger;
import java.time.temporal.TemporalUnit;

public interface CertificateFactory {
    GeneratedX509Certificate createX509Certificate(String cnName, String domain, GeneratedX509Certificate issuer, boolean isCA, BigInteger serialNumber, long validityAmount, TemporalUnit validityUnit);
}
