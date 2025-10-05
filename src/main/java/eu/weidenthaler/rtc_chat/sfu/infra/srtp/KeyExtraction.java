package eu.weidenthaler.rtc_chat.sfu.infra.srtp;

import java.util.Arrays;

public class KeyExtraction {

    private final int masterKeyLength;
    private final int masterSaltLength;

    KeyExtraction(int masterKeyLength, int masterSaltLength) {
        this.masterKeyLength = masterKeyLength;
        this.masterSaltLength = masterSaltLength;
    }

    public SrtpKey getKey(byte[] keyingMaterial) {
        if (keyingMaterial.length < getKeyLength()) {
            throw new IllegalStateException("Key length is too short. Actual: " + keyingMaterial.length + ", expected: " + getKeyLength());
        }
        byte[] clientWriteKey = Arrays.copyOfRange(keyingMaterial, 0, masterKeyLength);
        byte[] serverWriteKey = Arrays.copyOfRange(keyingMaterial, masterKeyLength, 2 * masterKeyLength);
        byte[] clientWriteSalt = Arrays.copyOfRange(keyingMaterial, 2 * masterKeyLength, 2 * masterKeyLength + masterSaltLength);
        byte[] serverWriteSalt = Arrays.copyOfRange(keyingMaterial, 2 * masterKeyLength + masterSaltLength, 2 * masterKeyLength + 2 * masterSaltLength);
        return new SrtpKey(clientWriteKey, serverWriteKey, clientWriteSalt, serverWriteSalt);
    }

    public int getKeyLength() {
        return 2 * masterKeyLength + 2 * masterSaltLength;
    }
}
