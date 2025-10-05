package eu.weidenthaler.rtc_chat.signaling.entity;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MapRoomRepository implements RoomRepository {

    private final Map<String, Room> roomMap;

    private MapRoomRepository() {
        roomMap = new ConcurrentHashMap<>();
    }

    @Override
    public Optional<Room> getById(String id) {
        Room room = roomMap.get(id);
        return Optional.ofNullable(room);
    }

    @Override
    public void save(String id, Room room) {
        roomMap.put(id, room);
    }

    @Override
    public void remove(String id) {
        roomMap.remove(id);
    }
}
