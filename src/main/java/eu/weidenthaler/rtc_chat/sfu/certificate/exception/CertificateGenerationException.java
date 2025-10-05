package eu.weidenthaler.rtc_chat.sfu.certificate.exception;

public class CertificateGenerationException extends RuntimeException {
    public CertificateGenerationException(String message, Throwable err) {
        super(message, err);
    }
}
