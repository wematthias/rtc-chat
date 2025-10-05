package eu.weidenthaler.rtc_chat.sfu.infra.dtls;

import eu.weidenthaler.rtc_chat.sfu.infra.srtp.SrtpKey;
import eu.weidenthaler.rtc_chat.sfu.infra.srtp.SrtpProfile;

import java.net.DatagramSocket;

public class DtlsHandshakeResult {

    private final DatagramSocket socket;
    private final SrtpKey key;
    private final SrtpProfile profile;

    DtlsHandshakeResult(DatagramSocket socket, SrtpKey key, SrtpProfile profile) {
        this.socket = socket;
        this.key = key;
        this.profile = profile;
    }

    public DatagramSocket getSocket() {
        return socket;
    }

    public SrtpKey getKey() {
        return key;
    }

    public SrtpProfile getProfile() {
        return profile;
    }
}
