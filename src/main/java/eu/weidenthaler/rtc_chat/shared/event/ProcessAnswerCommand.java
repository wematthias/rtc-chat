package eu.weidenthaler.rtc_chat.shared.event;

import org.jetbrains.annotations.NotNull;

public record ProcessAnswerCommand(
        String roomId,
        String participantId,
        String content
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "processAnswerCommand";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=processAnswerCommand, room=" + roomId + ", participant=" + participantId;
    }
}
