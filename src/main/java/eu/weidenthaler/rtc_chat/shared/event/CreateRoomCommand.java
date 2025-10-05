package eu.weidenthaler.rtc_chat.shared.event;

import org.jetbrains.annotations.NotNull;

public record CreateRoomCommand(
        String roomId
    ) implements ApplicationEvent {

    @Override
    public String getType() {
        return "createRoomCommand";
    }

    @NotNull
    @Override
    public String toString() {
        return "Event type=createRoomCommand, room=" + roomId;
    }
}
