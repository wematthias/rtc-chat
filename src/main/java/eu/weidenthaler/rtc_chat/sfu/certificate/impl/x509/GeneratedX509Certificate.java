package eu.weidenthaler.rtc_chat.sfu.certificate.impl.x509;

import eu.weidenthaler.rtc_chat.sfu.certificate.api.GeneratedCertificate;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.Formatter;

public class GeneratedX509Certificate implements GeneratedCertificate {
    private final X509Certificate certificate;
    private final PrivateKey privateKey;
    private final static String FINGERPRINT_DIGEST_ALGORITHM = "SHA-256";

    public GeneratedX509Certificate(X509Certificate certificate, PrivateKey privateKey) {
        this.certificate = certificate;
        this.privateKey = privateKey;
    }

    @Override
    public Certificate getCertificate() {
        return certificate;
    }

    @Override
    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    @Override
    public String getHexFingerprint() {
        byte[] encoded;
        try {
            encoded = certificate.getEncoded();
        } catch (CertificateEncodingException e) {
            throw new RuntimeException(e);
        }
        MessageDigest md;
        try {
            md = MessageDigest.getInstance(FINGERPRINT_DIGEST_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        byte[] digest = md.digest(encoded);

        StringBuilder hexStringBuilder = new StringBuilder();
        try (Formatter formatter = new Formatter(hexStringBuilder)) {
            for (byte b : digest) {
                formatter.format("%02X:", b);
            }
            hexStringBuilder.deleteCharAt(hexStringBuilder.length() - 1);
        }
        return hexStringBuilder.toString();
    }
}
