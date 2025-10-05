package eu.weidenthaler.rtc_chat.sfu.certificate.impl.impl.factory;

import eu.weidenthaler.rtc_chat.sfu.certificate.impl.bc.BcX509CertificateBuilder;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.factory.SelfSignedCertificateFactory;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.x509.GeneratedX509Certificate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigInteger;
import java.security.cert.X509Certificate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SelfSignedCertificateFactoryTest {

    @Mock
    BcX509CertificateBuilder bcX509CertificateBuilder;

    @Test
    public void constructorTest() {
        SelfSignedCertificateFactory factory = new SelfSignedCertificateFactory(bcX509CertificateBuilder);
    }

    @Test
    public void createX509CertificateTest() {
        String cnName = "cn_name";
        String domain = "dummy_domain";
        boolean isCA = false;
        BigInteger serialNumber = BigInteger.valueOf(42);
        long validityAmount = 1L;
        TemporalUnit validityUnit = ChronoUnit.DAYS;
        X509Certificate mockCert = mock(X509Certificate.class);
        when(bcX509CertificateBuilder.build(any(), any(), any(), any(), any(), any(), anyBoolean(), any(), anyLong(), any())).thenReturn(mockCert);

        SelfSignedCertificateFactory factory = new SelfSignedCertificateFactory(bcX509CertificateBuilder);
        GeneratedX509Certificate cert = factory.createX509Certificate(cnName, domain, null, isCA, serialNumber, validityAmount, validityUnit);

        assertEquals(cert.getCertificate(), mockCert);
        assertNotNull(cert.getPrivateKey());
    }

    @Test
    public void createX509CertificateNonNullIssuerTest() {
        String cnName = "cn_name";
        String domain = "dummy_domain";
        boolean isCA = false;
        BigInteger serialNumber = BigInteger.valueOf(42);
        long validityAmount = 1L;
        TemporalUnit validityUnit = ChronoUnit.DAYS;
        GeneratedX509Certificate mockIssuer = mock(GeneratedX509Certificate.class);

        SelfSignedCertificateFactory factory = new SelfSignedCertificateFactory(bcX509CertificateBuilder);

        assertThrows(IllegalArgumentException.class, () -> factory.createX509Certificate(cnName, domain, mockIssuer, isCA, serialNumber, validityAmount, validityUnit));
    }
}