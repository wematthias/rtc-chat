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
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class Writer implements Runnable {
    private final String id;
    private final String threadName;
    private final Map<Integer, Integer> ssrcMap;
    private final Inbox inbox;
    private final byte[] writeKey;
    private final byte[] writeSalt;
    private final SrtpPolicy policy;
    private final AtomicBoolean running;
    private final org.jitsi.utils.logging2.Logger cryptoContextLogger;
    private final Logger logger;
    private final DatagramSocket socket;
    private Thread worker;

    public Writer(String id, String threadName, Map<Integer, Integer> ssrcMap, byte[] writeKey, byte[] writeSalt, DatagramSocket socket, SrtpPolicy policy) {
        this.id = id;
        this.threadName = threadName;
        this.ssrcMap = ssrcMap;
        this.writeKey = writeKey;
        this.writeSalt = writeSalt;
        this.socket = socket;
        this.policy = policy;
        this.inbox = new Inbox();
        this.running = new AtomicBoolean(false);
        this.cryptoContextLogger = new LoggerImpl(getClass().getName() + "-" + id + "-" + threadName);
        this.logger = LogManager.getLogger(getClass().getName() + "-" + id + "-" + threadName);
    }

    @Override
    public synchronized void run() {
        worker = consumeThread(threadName);
    }

    public synchronized void shutdown() {
        running.set(false);
        worker.interrupt();
    }

    private Thread consumeThread(String name) {
        logger.trace("New consume thread=" + id + ": ssrcMap size: " + ssrcMap.size());
        running.set(true);
        return Thread.ofVirtual()
                .name(name)
                .start(() -> {
                    Map<Integer, SrtpCryptoContext> senderMap = new HashMap<>();
                    for (Integer s : ssrcMap.values()) {
                        senderMap.put(s, getSrtpCryptoContext(s));
                    }

                    while (running.get() && !Thread.currentThread().isInterrupted()) {
                        byte[] buffer;
                        try {
                            buffer = inbox.poll();
                        } catch (InterruptedException e) {
                            logger.debug("Inbox poll interrupted");
                            continue;
                        }
                        //System.out.println(id + ": Polled from queue");

                        int inboundSsrc = extractSsrc(buffer);
                        Integer outboundSsrc = ssrcMap.get(inboundSsrc);
                        if (outboundSsrc == null) {
                            logger.trace(id + ": Could not send, inbound ssrc unknown: " + inboundSsrc);
                            continue;
                        }

                        SrtpCryptoContext sender = senderMap.get(outboundSsrc);
                        if (sender == null) {
                            logger.trace(id + ": Could not send, outbound ssrc unknown: " + outboundSsrc);
                            continue;
                        }

                        rewriteSsrc(buffer, outboundSsrc);
                        ByteArrayBuffer byteBuffer = new ByteArrayBufferImpl(buffer, 0, buffer.length - 32);

                        try {
                            sender.transformPacket(byteBuffer);
                        } catch (GeneralSecurityException e) {
                            logger.info("Encrypting packed failed");
                        } catch (IllegalArgumentException e) {
                            logger.info("Got illegal argument to encryption function");
                            continue;
                        }
                        DatagramPacket outPacket = new DatagramPacket(byteBuffer.getBuffer(), byteBuffer.getOffset(), byteBuffer.getLength());
                        try {
                            socket.send(outPacket);
                        } catch (IOException e) {
                            logger.info("Sending packet failed");
                        }
                    }
                });
    }

    private static int extractSsrc(byte[] rtpPacket) {
        return ((rtpPacket[8] & 0xFF) << 24) |
                ((rtpPacket[9] & 0xFF) << 16) |
                ((rtpPacket[10] & 0xFF) << 8) |
                (rtpPacket[11] & 0xFF);
    }

    private SrtpCryptoContext getSrtpCryptoContext(int ssrc) {
        SrtpCryptoContext sender;
        try {
            sender = new SrtpCryptoContext(
                    true,
                    ssrc,
                    0,
                    writeKey,
                    writeSalt,
                    policy,
                    cryptoContextLogger);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
        return sender;
    }

    public void toInbox(byte[] packet) {
        inbox.offer(packet);
    }

    private void rewriteSsrc(byte[] packet, int ssrc) {
        packet[8] = (byte) ((ssrc >> 24) & 0xff);
        packet[9] = (byte) ((ssrc >> 16) & 0xff);
        packet[10] = (byte) ((ssrc >> 8) & 0xff);
        packet[11] = (byte) (ssrc & 0xff);
    }

    //private SrtcpCryptoContext getSrtcpCryptoContext(int ssrc) {
    //    SrtcpCryptoContext sender;
    //    try {
    //        sender = new SrtcpCryptoContext(
    //                ssrc,
    //                writeKey,
    //                writeSalt,
    //                policy,
    //                logger);
    //    } catch (GeneralSecurityException e) {
    //        throw new RuntimeException(e);
    //    }
    //    return sender;
    //}

    //private void sendPictureLossIndication(int ssrc, Map<Integer, SrtcpCryptoContext> map) {

    //    SrtcpCryptoContext sender = map.computeIfAbsent(ssrc, this::getSrtcpCryptoContext);

    //    byte[] pil = new PictureLossIndicationMessage(ssrc, ssrc - 1).getMessage();
    //    byte[] buffer = new byte[pil.length + 32];
    //    System.arraycopy(pil, 0, buffer, 0, pil.length);
    //    ByteArrayBuffer byteBuffer = new ByteArrayBufferImpl(buffer, 0, buffer.length - 32);
    //    try {
    //        sender.transformPacket(byteBuffer);
    //    } catch (GeneralSecurityException e) {
    //        logger.info("Encrypting PIL packed failed");
    //    }
    //    DatagramPacket outPacket = new DatagramPacket(byteBuffer.getBuffer(), byteBuffer.getOffset(), byteBuffer.getLength());
    //    try {
    //        socket.send(outPacket);
    //    } catch (IOException e) {
    //        logger.info("Sending PIL packet failed");
    //    }
    //}

    //private void sendFullIntraRequest(int ssrc, Map<Integer, SrtcpCryptoContext> map) {

    //    SrtcpCryptoContext sender = map.computeIfAbsent(ssrc, this::getSrtcpCryptoContext);

    //    byte[] fir = FullIntraRequestMessage.createFullIntraRequestMessage(ssrc, ssrc - 1, new long[]{ssrc - 1}).getMessage();
    //    byte[] buffer = new byte[fir.length + 32];
    //    System.arraycopy(fir, 0, buffer, 0, fir.length);
    //    ByteArrayBuffer byteBuffer = new ByteArrayBufferImpl(buffer, 0, buffer.length - 32);
    //    try {
    //        sender.transformPacket(byteBuffer);
    //    } catch (GeneralSecurityException e) {
    //        logger.info("Encrypting FIR packed failed");
    //    }
    //    DatagramPacket outPacket = new DatagramPacket(byteBuffer.getBuffer(), byteBuffer.getOffset(), byteBuffer.getLength());
    //    try {
    //        socket.send(outPacket);
    //    } catch (IOException e) {
    //        logger.info("Sending FIR packet failed");
    //    }
    //}
}
