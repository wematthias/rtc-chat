package eu.weidenthaler.rtc_chat.signaling.entity;

import org.springframework.stereotype.Component;

@Component
public class RoomFactory {

    private RoomFactory() {}

    public Room createRoom(String id) {
        return new Room(id);
    }
}
