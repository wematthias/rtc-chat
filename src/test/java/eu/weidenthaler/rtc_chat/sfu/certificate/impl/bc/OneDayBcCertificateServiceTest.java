package eu.weidenthaler.rtc_chat.sfu.certificate.impl.impl.bc;

import eu.weidenthaler.rtc_chat.sfu.certificate.api.GeneratedCertificate;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.bc.OneDayBcCertificateService;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.factory.SelfSignedCertificateFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigInteger;
import java.time.temporal.ChronoUnit;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OneDayBcCertificateServiceTest {

    @Mock
    private SelfSignedCertificateFactory selfSignedCertificateFactory;

    @InjectMocks
    private OneDayBcCertificateService oneDayBcCertificateService;

    @Test
    public void verifyFactoryWasCalledTest() {
        String certificateName = "cert_name";
        String domain = "dummy_domain";
        boolean isCA = false;
        BigInteger serialNumber = BigInteger.valueOf(42);

        GeneratedCertificate cert = oneDayBcCertificateService.createSelfSigned(certificateName, domain, isCA, serialNumber);

        verify(selfSignedCertificateFactory, times(1)).createX509Certificate(certificateName, domain, null, isCA, serialNumber, 1L, ChronoUnit.DAYS);
    }
}
