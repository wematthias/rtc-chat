package eu.weidenthaler.rtc_chat.signaling.entity;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import eu.weidenthaler.rtc_chat.signaling.event.domain.*;
import eu.weidenthaler.rtc_chat.signaling.valueobject.ParticipantSummary;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    @Test
    void constructorTest() {
        String id = "42";

        Room room = new Room(id);

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.contains(new RoomCreatedEvent(id)));
    }

    @Test
    void isEmptyTest() {
        String id = "42";
        Room room = new Room(id);
        assertTrue(room.isEmpty());

        String participantId = room.join();

        assertFalse(room.isEmpty());
    }

    @Test
    void joinNewParticipantTest() {
        String id = "42";
        Room room = new Room(id);

        String participantId = room.join();

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.contains(new JoinedEvent(id, participantId, List.of(participantId))));
    }

    @Test
    void leaveTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        room.leave(participantId);

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.contains(new LeftEvent(id, participantId, List.of())));
        assertTrue(events.contains(new RoomEmptiedEvent(id)));
    }

    @Test
    void leaveWrongIdTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        room.leave(participantId + "a");

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.stream().noneMatch(e -> e instanceof LeftEvent));
    }

    @Test
    void receiveAnswerTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        room.receiveAnswer(participantId);

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.contains(new AnswerReceivedEvent(id, participantId, List.of(participantId))));
    }

    @Test
    void receiveAnswerUnknownParticipantTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        room.receiveAnswer(participantId + "a");

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.stream().noneMatch(e -> e instanceof AnswerReceivedEvent));
    }

    @Test
    void receiveOfferTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        room.receiveOffer(participantId);

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.contains(new OfferReceivedEvent(id, participantId)));
    }

    @Test
    void receiveOfferUnknownParticipantTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        room.receiveOffer(participantId + "a");

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.stream().noneMatch(e -> e instanceof OfferReceivedEvent));
    }

    @Test
    void addStreamTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        room.addStream(participantId);

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.contains(new AddStreamEvent(id, participantId, List.of(participantId))));
    }

    @Test
    void addSecondStreamTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();
        room.addStream(participantId);
        room.pullDomainEvents();

        room.addStream(participantId);

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.stream().noneMatch(e -> e instanceof AddStreamEvent));
    }

    @Test
    void addStreamUnknownParticipantTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        room.addStream(participantId + "a");

        List<DomainEvent> events = room.pullDomainEvents();
        assertTrue(events.stream().noneMatch(e -> e instanceof AddStreamEvent));
    }

    @Test
    void getEmptyParticipantsSummaryTest() {
        String id = "42";
        Room room = new Room(id);

        List<ParticipantSummary> participantSummaries = room.getParticipantsSummary();

        assertTrue(participantSummaries.isEmpty());
    }

    @Test
    void getParticipantsSummaryTest() {
        String id = "42";
        Room room = new Room(id);
        String participantId = room.join();

        List<ParticipantSummary> participantSummaries = room.getParticipantsSummary();

        assertEquals(1, participantSummaries.size());
        ParticipantSummary participantSummary = participantSummaries.getFirst();
        assertEquals(participantId, participantSummary.id());
    }
}