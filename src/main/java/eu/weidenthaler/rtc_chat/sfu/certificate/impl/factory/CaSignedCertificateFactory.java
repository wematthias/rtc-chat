package eu.weidenthaler.rtc_chat.sfu.certificate.impl.factory;

import eu.weidenthaler.rtc_chat.sfu.certificate.api.CertificateFactory;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.x509.GeneratedX509Certificate;
import eu.weidenthaler.rtc_chat.sfu.certificate.api.X509CertificateBuilder;

import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.time.temporal.TemporalUnit;

public class CaSignedCertificateFactory implements CertificateFactory {
    private final X509CertificateBuilder builder;

    public CaSignedCertificateFactory(X509CertificateBuilder builder) {
        this.builder = builder;
    }

    /**
     * @param cnName The CN={name} of the certificate. When the certificate is for a domain it should be the domain name
     * @param domain Nullable. The DNS domain for the certificate.
     * @param issuer Issuer who signs this certificate. Null for a self-signed certificate
     * @param isCA   Can this certificate be used to sign other certificates
     * @return Newly created certificate with its private key
     */
    @Override
    public GeneratedX509Certificate createX509Certificate(String cnName, String domain, GeneratedX509Certificate issuer, boolean isCA, BigInteger serialNumber, long validityAmount, TemporalUnit validityUnit) {

        if (issuer == null) {
            throw new IllegalArgumentException("This concrete factory only supports ca-signed certificates, don't pass 'null' for the issuer.");
        }
        KeyPairGenerator keyGen;
        try {
            keyGen = KeyPairGenerator.getInstance("RSA");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        KeyPair certKeyPair = keyGen.generateKeyPair();
        X509Certificate X509Issuer = (X509Certificate) issuer.getCertificate();
        X509Certificate cert = builder.build(cnName, X509Issuer.getSubjectX500Principal().getName(), domain, certKeyPair.getPublic(), certKeyPair.getPrivate(), issuer.getPrivateKey(), isCA, serialNumber, validityAmount, validityUnit);
        return new GeneratedX509Certificate(cert, certKeyPair.getPrivate());
    }
}
