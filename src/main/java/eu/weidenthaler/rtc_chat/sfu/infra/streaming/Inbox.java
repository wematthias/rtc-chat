package eu.weidenthaler.rtc_chat.sfu.infra.streaming;

import java.util.concurrent.LinkedBlockingDeque;

public final class Inbox {
    private final static int QUEUE_CAPACITY = 1000;
    private final LinkedBlockingDeque<byte[]> inbox;

    public Inbox() {
        inbox = new LinkedBlockingDeque<>(QUEUE_CAPACITY);
    }

    public void offer(byte[] data) {
        if (!inbox.offerLast(data)) {
            inbox.removeFirst();
            inbox.offerLast(data);
        }
    }

    public byte[] poll() throws InterruptedException {
        return inbox.take();
    }
}
