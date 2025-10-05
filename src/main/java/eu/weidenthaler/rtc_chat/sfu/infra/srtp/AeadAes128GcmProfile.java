package eu.weidenthaler.rtc_chat.sfu.infra.srtp;

/*
 *  This implementation maps keying material to keys for the AEAD_AES_128_GCM algorithm
 *  Specification from RTC 7714:
 *
 *     +--------------------------------+------------------------------+
 *     | Parameter                      | Value                        |
 *     +--------------------------------+------------------------------+
 *     | Master key length              | 128 bits                     |
 *     | Master salt length             | 96 bits                      |
 *     | Key Derivation Function        | AES_CM PRF [RFC3711]         |
 *     | Maximum key lifetime (SRTP)    | 2^48 packets                 |
 *     | Maximum key lifetime (SRTCP)   | 2^31 packets                 |
 *     | Cipher (for SRTP and SRTCP)    | AEAD_AES_128_GCM             |
 *     | AEAD authentication tag length | 128 bits                     |
 *     +--------------------------------+------------------------------+
 */

import org.jitsi.srtp.SrtpPolicy;

public class AeadAes128GcmProfile implements SrtpProfile {

    private static final String NAME = "AEAD_AES_128_GCM";
    private static final int PROFILE_ID = 7;
    private static final int MASTER_KEY_LENGTH_BYTES = 16;
    private static final int MASTER_SALT_LENGTH_BYTES = 12;

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public int getSrtpProfileId() {
        return PROFILE_ID;
    }

    @Override
    public KeyExtraction createKeyExtraction() {
        return new KeyExtraction(MASTER_KEY_LENGTH_BYTES, MASTER_SALT_LENGTH_BYTES);
    }

    @Override
    public SrtpPolicy createSrtpPolicy() {
        return new SrtpPolicy(
                SrtpPolicy.AESGCM_ENCRYPTION,
                MASTER_KEY_LENGTH_BYTES,
                SrtpPolicy.NULL_AUTHENTICATION,
                0,
                16,
                MASTER_SALT_LENGTH_BYTES
        );
    }
}
