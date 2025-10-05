package eu.weidenthaler.rtc_chat.sfu.infra.streaming;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RoutingSession implements Dispatcher {
    private final Map<String, Reader> readers;
    private final Map<String, Writer> writers;

    public RoutingSession() {
        this.readers = new ConcurrentHashMap<>();
        this.writers = new ConcurrentHashMap<>();
    }

    public void addReader(String transportId, Reader reader) {
        readers.put(transportId, reader);
    }

    public void removeReader(String transportId) {
        readers.remove(transportId);
    }

    public void addWriter(String transportId, Writer writer) {
        writers.put(transportId, writer);
    }

    public void removeWriter(String transportId) {
        writers.remove(transportId);
    }

    public void startReader(String transportId) {
        readers.get(transportId).run(this);
    }

    public void stopReader(String transportId) {
        Reader reader = readers.get(transportId);
        if (reader != null) {
            readers.get(transportId).shutdown();
        }
    }

    public void startWriter(String transportId) {
        writers.get(transportId).run();
    }

    public void stopWriter(String transportId) {
        Writer writer = writers.get(transportId);
        if (writer != null) {
            writer.shutdown();
        }
    }

    @Override
    public void dispatch(String sourceId, byte[] message, int length) {
        for (Map.Entry<String, Writer> entry : writers.entrySet()) {
            String writerId = entry.getKey();
            if (writerId.equals(sourceId)) continue;
            Writer writer = entry.getValue();
            byte[] copyWithPadding = new byte[message.length + 32];
            System.arraycopy(message, 0, copyWithPadding, 0, length);
            writer.toInbox(copyWithPadding);
        }
    }

    public int getTransportCount() {
        return readers.size();
    }
}
