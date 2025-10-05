package eu.weidenthaler.rtc_chat.sfu.infra.transport;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class TransportIdGenerator {
    private final AtomicInteger runningId = new AtomicInteger(0);

    public String getNewId() {
        return String.valueOf(runningId.getAndIncrement());
    }
}
