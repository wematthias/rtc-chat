package eu.weidenthaler.rtc_chat.sfu.infra.streaming;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jitsi.service.neomedia.ByteArrayBufferImpl;
import org.jitsi.srtp.SrtpCryptoContext;
import org.jitsi.srtp.SrtpPolicy;
import org.jitsi.utils.ByteArrayBuffer;
import org.jitsi.utils.logging2.LoggerImpl;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class Reader {

    private static final int BUFFER_SIZE_BYTES = 2000;
    private final String id;
    private final String threadName;
    private final byte[] readKey;
    private final byte[] readSalt;
    private final SrtpPolicy policy;
    private final org.jitsi.utils.logging2.Logger cryptoContextLogger;
    private final Logger logger;
    private final DatagramSocket socket;
    private final List<Integer> ssrc;
    private final AtomicBoolean running;
    private Thread worker;

    public Reader(String id, String threadName, List<Integer> ssrc, byte[] readKey, byte[] readSalt, DatagramSocket socket, SrtpPolicy policy) {
        this.id = id;
        this.threadName = threadName;
        this.ssrc = ssrc;
        this.readKey = readKey;
        this.readSalt = readSalt;
        this.socket = socket;
        this.policy = policy;
        this.cryptoContextLogger = new LoggerImpl(getClass().getName() + "-" + id + "-" + threadName);
        this.logger = LogManager.getLogger(getClass().getName() + "-" + id + "-" + threadName);
        running = new AtomicBoolean(false);
    }

    public synchronized void run(Dispatcher dispatcher) {
        worker = readThread(id, threadName, dispatcher);
    }

    public synchronized void shutdown() {
        running.set(false);
        worker.interrupt();
    }

    private Thread readThread(String id, String name, Dispatcher relay) {
        running.set(true);
        return Thread.ofVirtual()
                .name(name)
                .start(() -> {
                    Map<Integer, SrtpCryptoContext> receiverMap = new HashMap<>();
                    for (Integer s : ssrc) {
                        receiverMap.put(s, getSrtpCryptoContext(s));
                    }

                    byte[] buffer = new byte[BUFFER_SIZE_BYTES];
                    byte[] ssrcBuffer = new byte[4];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                    while (running.get() && !Thread.currentThread().isInterrupted()) {
                        packet.setLength(BUFFER_SIZE_BYTES);
                        try {
                            socket.receive(packet);
                        } catch (IOException e) {
                            logger.debug("Receiving packet from socket failed.");
                            continue;
                        }
                        byte[] encrypted = Arrays.copyOfRange(buffer, packet.getOffset(), packet.getOffset() + packet.getLength());
                        ByteArrayBuffer receiveBuffer = new ByteArrayBufferImpl(encrypted, 0, encrypted.length);
                        receiveBuffer.readRegionToBuff(8, 4, ssrcBuffer);
                        int ssrc = extractSsrc(ssrcBuffer);
                        SrtpCryptoContext receiver = receiverMap.get(ssrc);
                        if (receiver == null) {
                            //System.out.println(id + ": Unknown ssrc: " + ssrc);
                            continue;
                        }
                        //System.out.println(id + ": Known ssrc: " + ssrc);

                        try {
                            receiver.reverseTransformPacket(receiveBuffer, false);
                        } catch (GeneralSecurityException e) {
                            throw new RuntimeException(e);
                        }
                        byte[] plainText = Arrays.copyOf(receiveBuffer.getBuffer(), receiveBuffer.getLength());
                        relay.dispatch(id, plainText, plainText.length);
                    }
                }
        );
    }

    private static int extractSsrc(byte[] rtpPacket) {
        return ((rtpPacket[0] & 0xFF) << 24) |
                ((rtpPacket[1] & 0xFF) << 16) |
                ((rtpPacket[2] & 0xFF) << 8) |
                (rtpPacket[3] & 0xFF);
    }

    private SrtpCryptoContext getSrtpCryptoContext(int ssrc) {
        SrtpCryptoContext receiver;
        try {
            receiver = new SrtpCryptoContext(
                    false,
                    ssrc,
                    0,
                    readKey,
                    readSalt,
                    policy,
                    cryptoContextLogger);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
        return receiver;
    }
}

