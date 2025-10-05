package eu.weidenthaler.rtc_chat.sfu.infra.dtls;

public class DtlsHandshakeException extends Exception {
    public DtlsHandshakeException(String error, Throwable throwable) {
        super(error, throwable);
    }
}
