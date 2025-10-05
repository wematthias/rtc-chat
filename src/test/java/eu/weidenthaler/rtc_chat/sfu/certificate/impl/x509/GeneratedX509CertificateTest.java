package eu.weidenthaler.rtc_chat.sfu.certificate.impl.impl.x509;

import eu.weidenthaler.rtc_chat.sfu.certificate.impl.x509.GeneratedX509Certificate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GeneratedX509CertificateTest {

    private static X509Certificate x509Certificate;
    private static PrivateKey privateKey;

    @BeforeAll
    public static void readCertificateAndPrivateKeyFromFile() throws CertificateException, IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        FileInputStream is = new FileInputStream("src/test/resources/2048b-rsa-example-cert.der");
        CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
        x509Certificate = (X509Certificate) certificateFactory.generateCertificate(is);

        byte[] keypair = Files.readAllBytes(Paths.get("src/test/resources/2048b-rsa-example-keypair-pkcs8.der"));
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keypair);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        privateKey = keyFactory.generatePrivate(keySpec);

        if (x509Certificate == null | privateKey == null) {
            throw new RuntimeException("x509 certificate or private key read from file are null.");
        }
    }

    @Test
    void constructorAllArgsTest() {
        GeneratedX509Certificate generatedX509Certificate = new GeneratedX509Certificate(x509Certificate, privateKey);
    }
    @Test
    void getCertificate() {
        GeneratedX509Certificate generatedX509Certificate = new GeneratedX509Certificate(x509Certificate, privateKey);
        assertEquals(generatedX509Certificate.getCertificate(), x509Certificate);
    }

    @Test
    void getPrivateKey() {
        GeneratedX509Certificate generatedX509Certificate = new GeneratedX509Certificate(x509Certificate, privateKey);
        assertEquals(generatedX509Certificate.getPrivateKey(), privateKey);
    }

    @Test
    void getHexFingerprintTest() throws FileNotFoundException, CertificateException {
        GeneratedX509Certificate generatedX509Certificate = new GeneratedX509Certificate(x509Certificate, privateKey);

        String fingerprint = generatedX509Certificate.getHexFingerprint();

        // Generated with: openssl x509 -noout -fingerprint -sha256 -inform der -in 2048b-rsa-example-cert.der
        assertEquals("07:8A:65:6E:36:70:49:9C:99:1B:B0:27:46:82:05:8A:F7:BD:C0:5F:C4:62:C6:05:F0:F8:95:81:79:81:6C:D7", fingerprint);
    }
}
