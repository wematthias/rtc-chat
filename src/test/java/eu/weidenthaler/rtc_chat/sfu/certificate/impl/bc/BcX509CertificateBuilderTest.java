package eu.weidenthaler.rtc_chat.sfu.certificate.impl.impl.bc;

import eu.weidenthaler.rtc_chat.sfu.certificate.exception.CertificateGenerationException;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.bc.BcX509CertificateBuilder;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.security.*;
import java.security.cert.CertificateExpiredException;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BcX509CertificateBuilderTest {

    @Test
    public void hasPublicConstructor() {
        BcX509CertificateBuilder certificateBuilder = new BcX509CertificateBuilder();
    }

    @Test
    public void buildNotCATest() throws Exception {
        BcX509CertificateBuilder certificateBuilder = new BcX509CertificateBuilder();
        String subject = "subject_name";
        String issuer = "issuer_name";
        String domain = "dummy_domain";
        boolean isCA = false;
        BigInteger serialNumber = BigInteger.valueOf(42);
        long validityAmount = 3;
        TemporalUnit validityUnit = ChronoUnit.DAYS;
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        KeyPair CACertKeyPair = keyGen.generateKeyPair();
        KeyPair certKeyPair = keyGen.generateKeyPair();

        X509Certificate cert = certificateBuilder.build(subject, issuer, domain, certKeyPair.getPublic(), certKeyPair.getPrivate(), CACertKeyPair.getPrivate(), isCA, serialNumber, validityAmount, validityUnit);

        cert.verify(CACertKeyPair.getPublic());
        assertEquals("CN=" + subject, cert.getSubjectX500Principal().getName());
        assertEquals("CN=" + issuer, cert.getIssuerX500Principal().getName());
        cert.checkValidity(Date.from(Instant.now().plusSeconds((long) (3600 * 24 * (validityAmount * 0.9)))));
        assertThrows(CertificateExpiredException.class, () -> cert.checkValidity(Date.from(Instant.now().plusSeconds((long) (3600 * 24 * (validityAmount * 1.1))))));
        assertEquals(serialNumber, cert.getSerialNumber());
        assertEquals(isCA, cert.getBasicConstraints() >= 0);
        assertTrue(getDomain(cert).contains(domain));
    }

    @Test
    public void buildIsCATest() throws Exception {
        BcX509CertificateBuilder certificateBuilder = new BcX509CertificateBuilder();
        String subject = "subject_name";
        String issuer = "issuer_name";
        String domain = "dummy_domain";
        boolean isCA = true;
        BigInteger serialNumber = BigInteger.valueOf(42);
        long validityAmount = 3;
        TemporalUnit validityUnit = ChronoUnit.DAYS;
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        KeyPair CACertKeyPair = keyGen.generateKeyPair();
        KeyPair certKeyPair = keyGen.generateKeyPair();
        X509Certificate cert = certificateBuilder.build(subject, issuer, domain, certKeyPair.getPublic(), certKeyPair.getPrivate(), CACertKeyPair.getPrivate(), isCA, serialNumber, validityAmount, validityUnit);

        cert.verify(CACertKeyPair.getPublic());
        assertEquals("CN=" + subject, cert.getSubjectX500Principal().getName());
        assertEquals("CN=" + issuer, cert.getIssuerX500Principal().getName());
        cert.checkValidity(Date.from(Instant.now().plusSeconds((long) (3600 * 24 * (validityAmount * 0.9)))));
        assertThrows(CertificateExpiredException.class, () -> cert.checkValidity(Date.from(Instant.now().plusSeconds((long) (3600 * 24 * (validityAmount * 1.1))))));
        assertEquals(serialNumber, cert.getSerialNumber());
        assertEquals(isCA, cert.getBasicConstraints() >= 0);
        assertTrue(getDomain(cert).contains(domain));
    }

    @Test
    public void buildNotCANoDomainTest() throws Exception {
        BcX509CertificateBuilder certificateBuilder = new BcX509CertificateBuilder();
        String subject = "subject_name";
        String issuer = "issuer_name";
        boolean isCA = false;
        BigInteger serialNumber = BigInteger.valueOf(42);
        long validityAmount = 3;
        TemporalUnit validityUnit = ChronoUnit.DAYS;
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        KeyPair CACertKeyPair = keyGen.generateKeyPair();
        KeyPair certKeyPair = keyGen.generateKeyPair();

        X509Certificate cert = certificateBuilder.build(subject, issuer, null, certKeyPair.getPublic(), certKeyPair.getPrivate(), CACertKeyPair.getPrivate(), isCA, serialNumber, validityAmount, validityUnit);

        cert.verify(CACertKeyPair.getPublic());
        assertEquals("CN=" + subject, cert.getSubjectX500Principal().getName());
        assertEquals("CN=" + issuer, cert.getIssuerX500Principal().getName());
        cert.checkValidity(Date.from(Instant.now().plusSeconds((long) (3600 * 24 * (validityAmount * 0.9)))));
        assertThrows(CertificateExpiredException.class, () -> cert.checkValidity(Date.from(Instant.now().plusSeconds((long) (3600 * 24 * (validityAmount * 1.1))))));
        assertEquals(serialNumber, cert.getSerialNumber());
        assertEquals(isCA, cert.getBasicConstraints() >= 0);
        assertTrue(getDomain(cert).isEmpty());
    }

    @Test
    public void buildCertificateGenerationExceptionTest() throws Exception {
        BcX509CertificateBuilder certificateBuilder = new BcX509CertificateBuilder();
        String subject = "subject_name";
        String issuer = "issuer_name";
        boolean isCA = false;
        BigInteger serialNumber = BigInteger.valueOf(42);
        long validityAmount = 3;
        TemporalUnit validityUnit = ChronoUnit.DAYS;
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        KeyPair CACertKeyPair = keyGen.generateKeyPair();
        KeyPair certKeyPair = keyGen.generateKeyPair();

        assertThrows(CertificateGenerationException.class, () -> certificateBuilder.build(subject, issuer, null, certKeyPair.getPublic(), certKeyPair.getPrivate(), null, isCA, serialNumber, validityAmount, validityUnit));
    }

    public static List<String> getDomain(X509Certificate cert) throws Exception {
        Collection<List<?>> sanCollection = cert.getSubjectAlternativeNames();
        List<String> result = new ArrayList<>();
        if (sanCollection != null) {
            for (List<?> san : sanCollection) {
                Integer type = (Integer) san.get(0);
                if (type == 2) {
                    result.add((String) san.get(1));
                }
            }
        }
        return result;
    }
}
