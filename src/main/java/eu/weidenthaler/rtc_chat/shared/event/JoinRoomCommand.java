package eu.weidenthaler.rtc_chat.shared.event;

import org.jetbrains.annotations.NotNull;

public record JoinRoomCommand(
        String room,
        String newParticipant
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "joinRoomCommand";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=joinRoomCommand, room=" + room + ", newParticipant=" + newParticipant;
    }
}

