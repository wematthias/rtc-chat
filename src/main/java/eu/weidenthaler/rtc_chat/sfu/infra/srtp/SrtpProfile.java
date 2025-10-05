package eu.weidenthaler.rtc_chat.sfu.infra.srtp;

import org.jitsi.srtp.SrtpPolicy;

public interface SrtpProfile {

    String getName();
    int getSrtpProfileId();
    KeyExtraction createKeyExtraction();
    SrtpPolicy createSrtpPolicy();
}
