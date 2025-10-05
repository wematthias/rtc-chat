package eu.weidenthaler.rtc_chat.sfu.infra.dtls;

import eu.weidenthaler.rtc_chat.sfu.infra.srtp.KeyExtraction;
import eu.weidenthaler.rtc_chat.sfu.infra.srtp.SrtpKey;
import eu.weidenthaler.rtc_chat.sfu.infra.srtp.SrtpProfile;
import org.bouncycastle.crypto.params.AsymmetricKeyParameter;
import org.bouncycastle.crypto.util.PrivateKeyFactory;
import org.bouncycastle.tls.*;
import org.bouncycastle.tls.crypto.TlsCertificate;
import org.bouncycastle.tls.crypto.TlsCrypto;
import org.bouncycastle.tls.crypto.TlsCryptoParameters;
import org.bouncycastle.tls.crypto.impl.bc.BcDefaultTlsCredentialedSigner;
import org.bouncycastle.tls.crypto.impl.bc.BcTlsCertificate;
import org.bouncycastle.tls.crypto.impl.bc.BcTlsCrypto;

import java.io.IOException;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.util.Hashtable;
import java.util.List;

public class CustomDtlsServer extends DefaultTlsServer {

    private TlsServerContext context;
    private final Certificate certificate;
    private final PrivateKey privateKey;
    private final List<SrtpProfile> supportedProfiles;
    private SrtpProfile chosenProfile;
    private KeyExtraction keyExtraction;
    private byte[] keyingMaterial;

    public CustomDtlsServer(TlsCrypto crypto, Certificate certificate, PrivateKey privateKey, List<SrtpProfile> supportedProfiles) {
        super(crypto);
        this.certificate = certificate;
        this.privateKey = privateKey;
        this.supportedProfiles = supportedProfiles;
    }

    @Override
    public void init(TlsServerContext tlsServerContext) {
        this.context = tlsServerContext;
        super.init(tlsServerContext);
    }

    @Override
    public ProtocolVersion getServerVersion() {
        return ProtocolVersion.DTLSv12;
    }

    @Override
    public ProtocolVersion[] getProtocolVersions() {
        return new ProtocolVersion[]{ProtocolVersion.DTLSv10, ProtocolVersion.DTLSv12};
    }

    @Override
    protected TlsCredentialedSigner getRSASignerCredentials() throws IOException {
        TlsCrypto crypto = context.getCrypto();
        TlsCryptoParameters cryptoParams = new TlsCryptoParameters(context);

        // TODO check algorithm
        SignatureAndHashAlgorithm signatureAndHashAlgorithm = SignatureAndHashAlgorithm.rsa_pss_rsae_sha256;

        org.bouncycastle.tls.Certificate bouncyCastleCertificate;
        try {
            org.bouncycastle.asn1.x509.Certificate tls = BcTlsCertificate.parseCertificate(certificate.getEncoded());
            TlsCertificate[] tlsCertificates = new TlsCertificate[] {new BcTlsCertificate((BcTlsCrypto) crypto, tls)};
            bouncyCastleCertificate = new org.bouncycastle.tls.Certificate(tlsCertificates);
        } catch (CertificateEncodingException e) {
            throw new RuntimeException(e);
        }
        AsymmetricKeyParameter asymmetricKeyParameter = PrivateKeyFactory.createKey(privateKey.getEncoded());
        return new BcDefaultTlsCredentialedSigner(cryptoParams, (BcTlsCrypto) crypto, asymmetricKeyParameter, bouncyCastleCertificate, signatureAndHashAlgorithm);
    }

    @Override
    public CertificateRequest getCertificateRequest() {
        // ClientSession is not expected to send any certificate
        return null;
    }

    @Override
    public void notifyClientCertificate(org.bouncycastle.tls.Certificate clientCertificate) {
        // ClientSession is not expected to send any certificate
    }

    @Override
    public Hashtable getServerExtensions() throws IOException {
        Hashtable extensions = super.getServerExtensions();
        int[] supportedProfileIds = new int[supportedProfiles.size()];
        for (int i = 0; i < supportedProfiles.size(); i++) {
            supportedProfileIds[i] = supportedProfiles.get(i).getSrtpProfileId();
        }
        UseSRTPData srtpExtension = new UseSRTPData(supportedProfileIds, null);
        TlsSRTPUtils.addUseSRTPExtension(extensions, srtpExtension);
        return extensions;
    }

    @Override
    public void processClientExtensions(Hashtable clientExtensions) throws IOException {
        super.processClientExtensions(clientExtensions);

        UseSRTPData srtpExtension = TlsSRTPUtils.getUseSRTPExtension(clientExtensions);
        int[] srtpProfiles = srtpExtension.getProtectionProfiles();

        for (int profile : srtpProfiles) {
            for (SrtpProfile supportedProfile : supportedProfiles) {
                if (profile == supportedProfile.getSrtpProfileId()) {
                    chosenProfile = supportedProfile;
                    return;
                }
            }
        }
        throw new IllegalStateException("No common srtp profiles found");
    }

    @Override
    public void notifyHandshakeComplete() {
        if (chosenProfile == null) {
            throw new IllegalStateException("No chosen srtp profile found after the handshake completed.");
        }
        keyExtraction = chosenProfile.createKeyExtraction();
        keyingMaterial = exportKeyingMaterial(keyExtraction.getKeyLength());
    }

    private byte[] exportKeyingMaterial(int keyLength) {
        return context.exportKeyingMaterial("EXTRACTOR-dtls_srtp", null, keyLength);
    }

    public SrtpKey getSrtpKey() {
        if (keyExtraction == null || keyingMaterial == null) {
            throw new IllegalStateException("Handshake hasn't completed (yet).");
        }
        return keyExtraction.getKey(keyingMaterial);
    }

    public SrtpProfile getProfile() {
        return chosenProfile;
    }
}
