package eu.weidenthaler.rtc_chat.shared.event;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record AddStreamCommand(
        String roomId,
        String participantId,
        List<String> participants
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "addStreamCommand";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=addStreamCommand, room=" + roomId + ", participant=" + participantId + ", participants=" + participants;
    }
}
