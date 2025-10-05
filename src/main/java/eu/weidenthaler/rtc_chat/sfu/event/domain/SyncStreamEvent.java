package eu.weidenthaler.rtc_chat.sfu.event.domain;

import eu.weidenthaler.rtc_chat.sfu.valueobject.StreamId;
import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import org.jetbrains.annotations.NotNull;

public record SyncStreamEvent(
        String sessionId,
        StreamId streamId
    ) implements DomainEvent {

    @Override
    public String getType() {
        return "syncStreamEvent";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=syncStreamEvent, sessionId=" + sessionId + ", streamId=" + streamId;
    }
}

