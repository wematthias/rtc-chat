package eu.weidenthaler.rtc_chat.sfu.certificate.impl.bc;

import eu.weidenthaler.rtc_chat.sfu.certificate.api.X509CertificateBuilder;
import eu.weidenthaler.rtc_chat.sfu.certificate.exception.CertificateGenerationException;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.bouncycastle.cert.CertIOException;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.math.BigInteger;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.TemporalUnit;
import java.util.Date;

public class BcX509CertificateBuilder implements X509CertificateBuilder {
    private static final String SIGNING_ALGORITHM = "SHA256WithRSA";

    public BcX509CertificateBuilder() {}

    @Override
    public X509Certificate build(String subject, String issuer, String domain, PublicKey publicKey, PrivateKey privateKey, PrivateKey issuerPrivateKey, boolean isCA, BigInteger serialNumber, long validityAmount, TemporalUnit validityUnit) {
        Instant validFrom = Instant.now();
        Instant validUntil = validFrom.plus(validityAmount, validityUnit);

        X500Name subjectName = new X500Name("CN=" + subject);
        X500Name issuerName = new X500Name("CN=" + issuer);

        JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(
                issuerName,
                serialNumber,
                Date.from(validFrom), Date.from(validUntil),
                subjectName, publicKey);

        X509Certificate cert;
        try {
            if (isCA) {
                builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(isCA));
            }
            if (domain != null) {
                builder.addExtension(Extension.subjectAlternativeName, false,
                        new GeneralNames(new GeneralName(GeneralName.dNSName, domain)));
            }

            // Finally, sign the certificate:
            ContentSigner signer;
            signer = new JcaContentSignerBuilder(SIGNING_ALGORITHM).build(issuerPrivateKey);
            X509CertificateHolder certHolder = builder.build(signer);
            cert = new JcaX509CertificateConverter().getCertificate(certHolder);
        } catch (CertificateException | OperatorCreationException | CertIOException e) {
            throw new CertificateGenerationException("Certificate generation failed.", e);
        }
        return cert;
    }
}
