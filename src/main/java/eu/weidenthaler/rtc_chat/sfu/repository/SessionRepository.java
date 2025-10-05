package eu.weidenthaler.rtc_chat.sfu.repository;

import eu.weidenthaler.rtc_chat.sfu.entity.Session;

import java.util.Optional;

public interface SessionRepository {
    Optional<Session> findById(String id);

    void save(String id, Session session);

    void remove(String id);
}
