package eu.weidenthaler.rtc_chat.signaling.entity;

import java.util.Optional;

public interface RoomRepository {
    Optional<Room> getById(String id);

    void save(String id, Room Room);

    void remove(String id);
}
