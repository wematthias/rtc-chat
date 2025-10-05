package eu.weidenthaler.rtc_chat.sfu.certificate.impl.impl.factory;

import eu.weidenthaler.rtc_chat.sfu.certificate.impl.bc.BcX509CertificateBuilder;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.factory.CaSignedCertificateFactory;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.x509.GeneratedX509Certificate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.security.auth.x500.X500Principal;
import java.math.BigInteger;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CaSignedCertificateFactoryTest {

    @Mock
    BcX509CertificateBuilder bcX509CertificateBuilder;

    @Test
    public void constructorTest() {
         CaSignedCertificateFactory factory = new CaSignedCertificateFactory(bcX509CertificateBuilder);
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
        X500Principal mockPrincipal = mock(X500Principal.class);
        when(mockCert.getSubjectX500Principal()).thenReturn(mockPrincipal);
        when(mockPrincipal.getName()).thenReturn("CN=abc");
        PrivateKey mockPrivateKey = mock(PrivateKey.class);
        GeneratedX509Certificate mockGeneratedCert = mock(GeneratedX509Certificate.class);
        when(mockGeneratedCert.getCertificate()).thenReturn(mockCert);
        when(mockGeneratedCert.getPrivateKey()).thenReturn(mockPrivateKey);
        when(bcX509CertificateBuilder.build(any(), any(), any(), any(), any(), any(), anyBoolean(), any(), anyLong(), any())).thenReturn(mockCert);

        CaSignedCertificateFactory factory = new CaSignedCertificateFactory(bcX509CertificateBuilder);
        GeneratedX509Certificate cert = factory.createX509Certificate(cnName, domain, mockGeneratedCert, isCA, serialNumber, validityAmount, validityUnit);

        assertEquals(cert.getCertificate(), mockCert);
        assertNotNull(cert.getPrivateKey());
    }

    @Test
    public void createX509CertificateNoIssuerTest() {
        String cnName = "cn_name";
        String domain = "dummy_domain";
        boolean isCA = false;
        BigInteger serialNumber = BigInteger.valueOf(42);
        long validityAmount = 1L;
        TemporalUnit validityUnit = ChronoUnit.DAYS;

        CaSignedCertificateFactory factory = new CaSignedCertificateFactory(bcX509CertificateBuilder);
        assertThrows(IllegalArgumentException.class, () -> factory.createX509Certificate(cnName, domain, null, isCA, serialNumber, validityAmount, validityUnit));
    }

}