package eu.weidenthaler.rtc_chat.config;

import eu.weidenthaler.rtc_chat.sfu.certificate.impl.bc.BcX509CertificateBuilder;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.bc.OneDayBcCertificateService;
import eu.weidenthaler.rtc_chat.sfu.certificate.impl.factory.SelfSignedCertificateFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CertificateConfig {
    @Bean
    public SelfSignedCertificateFactory selfSignedCertificateFactory() {
        return new SelfSignedCertificateFactory(new BcX509CertificateBuilder());
    }

    @Bean
    public OneDayBcCertificateService oneDayBcCertificateService(SelfSignedCertificateFactory factory) {
        return new OneDayBcCertificateService(factory);
    }
}
