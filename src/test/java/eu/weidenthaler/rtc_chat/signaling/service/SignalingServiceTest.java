package eu.weidenthaler.rtc_chat.signaling.service;

import eu.weidenthaler.rtc_chat.shared.event.DomainEvent;
import eu.weidenthaler.rtc_chat.shared.event.EventPublisher;
import eu.weidenthaler.rtc_chat.shared.event.JoinRoomCommand;
import eu.weidenthaler.rtc_chat.signaling.entity.Room;
import eu.weidenthaler.rtc_chat.signaling.entity.RoomFactory;
import eu.weidenthaler.rtc_chat.signaling.entity.RoomRepository;
import eu.weidenthaler.rtc_chat.signaling.event.application.RoomDeletedEvent;
import eu.weidenthaler.rtc_chat.signaling.event.domain.*;
import eu.weidenthaler.rtc_chat.signaling.messages.ParticipantListMessage;
import eu.weidenthaler.rtc_chat.signaling.messages.StreamMapMessage;
import eu.weidenthaler.rtc_chat.signaling.valueobject.ParticipantSummary;
import eu.weidenthaler.rtc_chat.signaling.websocket.outbound.ClientNotificationService;
import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConnectionInfo;
import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConnectionRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SignalingServiceTest {

    private RoomRepository roomRepository;
    private RoomFactory roomFactory;
    private ConnectionRegistry connectionRegistry;
    private EventPublisher eventPublisher;
    private ClientNotificationService clientNotificationService;
    private SignalingService service;

    @BeforeEach
    void setUp() {
        roomRepository = mock(RoomRepository.class);
        roomFactory = mock(RoomFactory.class);
        connectionRegistry = mock(ConnectionRegistry.class);
        eventPublisher = mock(EventPublisher.class);
        clientNotificationService = mock(ClientNotificationService.class);

        service = new SignalingService(
                roomRepository,
                roomFactory,
                eventPublisher,
                clientNotificationService,
                connectionRegistry
        );
    }

    @Test
    void joinRoomTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.empty());
        Room room = mock(Room.class);
        when(roomRepository.getById(roomId)).thenReturn(Optional.empty());
        when(roomFactory.createRoom(roomId)).thenReturn(room);
        when(room.join()).thenReturn(participantId);
        JoinedEvent joinedEvent = new JoinedEvent(roomId, participantId, List.of(participantId));
        when(room.pullDomainEvents()).thenReturn(List.of(joinedEvent));

        service.joinRoom(connectionId, roomId);

        verify(roomRepository).save(roomId, room);
        verify(connectionRegistry).addRoomAndParticipant(connectionId, roomId, participantId);
        verify(eventPublisher).publishDomainEvent(joinedEvent);
        verify(eventPublisher).publishApplicationEvent(new JoinRoomCommand(roomId, participantId));
    }

    @Test
    void joinRoomAlreadyJoinedTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";

        when(connectionRegistry.getById(connectionId))
                .thenReturn(Optional.of(new ConnectionInfo(null).addRoomAndParticipant(roomId, participantId)));

        service.joinRoom(connectionId, roomId);

        verifyNoInteractions(roomRepository, roomFactory, eventPublisher);
    }

    @Test
    void leaveRoomDoNothingTest() {
        String connectionId = "c42";
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.empty());

        service.leaveRoom(connectionId);

        verifyNoInteractions(roomRepository, eventPublisher);
    }

    @Test
    void leaveRoomNoRoomTest() {
        String connectionId = "c42";
        ConnectionInfo info = new ConnectionInfo(null);
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.of(info));

        service.leaveRoom(connectionId);

        verifyNoInteractions(roomRepository, eventPublisher);
    }

    @Test
    void leaveRoomTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        ConnectionInfo info = new ConnectionInfo(null).addRoomAndParticipant(roomId, participantId);
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.of(info));
        Room room = mock(Room.class);
        when(roomRepository.getById(roomId)).thenReturn(Optional.of(room));
        doNothing().when(room).leave(participantId);
        DomainEvent leftEvent = new LeftEvent(roomId, participantId, List.of()); // example domain event
        when(room.pullDomainEvents()).thenReturn(List.of(leftEvent));

        service.leaveRoom(connectionId);

        verify(room).leave(participantId);
        verify(roomRepository).save(roomId, room);
        verify(eventPublisher).publishDomainEvent(leftEvent);
        verify(eventPublisher, never()).publishApplicationEvent(any());
        verify(roomRepository, never()).remove(any());
    }

    @Test
    void leaveRoomRemoveEmptyRoomTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        ConnectionInfo info = new ConnectionInfo(null).addRoomAndParticipant(roomId, participantId);
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.of(info));
        Room room = mock(Room.class);
        when(roomRepository.getById(roomId)).thenReturn(Optional.of(room));
        doNothing().when(room).leave(participantId);
        RoomEmptiedEvent emptiedEvent = new RoomEmptiedEvent(roomId);
        when(room.pullDomainEvents()).thenReturn(List.of(emptiedEvent));

        service.leaveRoom(connectionId);

        verify(room).leave(participantId);
        verify(roomRepository).save(roomId, room);
        verify(eventPublisher).publishDomainEvent(emptiedEvent);
        verify(roomRepository).remove(roomId);
        verify(eventPublisher).publishApplicationEvent(new RoomDeletedEvent(roomId));
    }

    @Test
    void receiveAnswerNoConnectionTest() {
        String connectionId = "c42";
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.empty());

        service.receiveAnswer(connectionId, "sdp-answer");

        verifyNoInteractions(roomRepository, eventPublisher);
    }

    @Test
    void receiveAnswerNoRoomTest() {
        String connectionId = "c42";
        ConnectionInfo info = new ConnectionInfo(null).addRoomAndParticipant(null, "p42");
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.of(info));

        service.receiveAnswer(connectionId, "sdp-answer");

        verifyNoInteractions(roomRepository, eventPublisher);
    }

    @Test
    void receiveAnswerPublishedEventsTest() {
        String connId = "c42";
        String roomId = "42";
        String participantId = "p42";
        String content = "sdp-answer";
        ConnectionInfo info = new ConnectionInfo(null).addRoomAndParticipant(roomId, participantId);
        when(connectionRegistry.getById(connId)).thenReturn(Optional.of(info));
        Room room = mock(Room.class);
        when(roomRepository.getById(roomId)).thenReturn(Optional.of(room));
        doNothing().when(room).receiveAnswer(participantId);
        DomainEvent genericEvent = new AnswerReceivedEvent(null, null, null);
        when(room.pullDomainEvents()).thenReturn(List.of(genericEvent));

        service.receiveAnswer(connId, content);

        verify(room).receiveAnswer(participantId);
        verify(roomRepository).save(roomId, room);
        verify(eventPublisher).publishDomainEvent(genericEvent);
    }

    @Test
    void processCreatedOfferNoConnectionTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        when(connectionRegistry.findConnectionIdByRoomAndParticipant(roomId, participantId)).thenReturn(Optional.empty());

        service.processCreatedOffer(roomId, participantId, "sdp-offer");

        verifyNoInteractions(roomRepository, eventPublisher);
    }

    @Test
    void processCreatedOfferNoRoomTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        when(connectionRegistry.findConnectionIdByRoomAndParticipant(roomId, participantId)).thenReturn(Optional.of(connectionId));
        when(roomRepository.getById(roomId)).thenReturn(Optional.empty());

        service.processCreatedOffer(roomId, participantId, "sdp-offer");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void processCreatedOfferTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        Room room = mock(Room.class);
        when(connectionRegistry.findConnectionIdByRoomAndParticipant(roomId, participantId)).thenReturn(Optional.of(connectionId));
        when(roomRepository.getById(roomId)).thenReturn(Optional.of(room));
        doNothing().when(room).receiveOffer(participantId);
        DomainEvent genericEvent = new OfferReceivedEvent(roomId, participantId);
        when(room.pullDomainEvents()).thenReturn(List.of(genericEvent));

        service.processCreatedOffer(roomId, participantId, "sdp-offer");

        verify(room).receiveOffer(participantId);
        verify(roomRepository).save(roomId, room);
        verify(eventPublisher).publishDomainEvent(genericEvent);
    }

    @Test
    void addStreamNoConnectionTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.empty());

        service.addStream(connectionId);

        verifyNoInteractions(roomRepository, eventPublisher);
    }

    @Test
    void addStreamNoRoomTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        ConnectionInfo info = new ConnectionInfo(null).addRoomAndParticipant(roomId, participantId);
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.of(info));
        when(roomRepository.getById(roomId)).thenReturn(Optional.empty());

        service.addStream(connectionId);

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void addStreamTest() {
        String connectionId = "c42";
        String roomId = "42";
        String participantId = "p42";
        ConnectionInfo info = new ConnectionInfo(null).addRoomAndParticipant(roomId, participantId);
        when(connectionRegistry.getById(connectionId)).thenReturn(Optional.of(info));
        Room room = mock(Room.class);
        doNothing().when(room).addStream(connectionId);
        when(roomRepository.getById(roomId)).thenReturn(Optional.of(room));
        DomainEvent genericEvent = new AddStreamEvent(roomId, participantId, List.of(participantId));
        when(room.pullDomainEvents()).thenReturn(List.of(genericEvent));

        service.addStream(connectionId);

        verify(room).addStream(participantId);
        verify(roomRepository).save(roomId, room);
        verify(eventPublisher).publishDomainEvent(genericEvent);
    }

    @Test
    void broadcastParticipantListNotifyAllConnectionsTest() {
        String roomId = "42";
        Room room = mock(Room.class);
        List<ParticipantSummary> participants = List.of(
                new ParticipantSummary("p1", "Alice", "pState1"),
                new ParticipantSummary("p2", "Bob", "pState2")
        );
        when(roomRepository.getById(roomId)).thenReturn(Optional.of(room));
        when(room.getParticipantsSummary()).thenReturn(participants);
        Map<String, ConnectionInfo> connections = new HashMap<>();
        connections.put("conn1", new ConnectionInfo(null, roomId, "p1"));
        connections.put("conn2", new ConnectionInfo(null, roomId, "p2"));
        when(connectionRegistry.findByRoomId(roomId)).thenReturn(connections);

        service.broadcastParticipantList(roomId);

        verify(clientNotificationService).notify(
                eq("conn1"),
                eq(new ParticipantListMessage("p1", participants).toJson())
        );
        verify(clientNotificationService).notify(
                eq("conn2"),
                eq(new ParticipantListMessage("p2", participants).toJson())
        );
        verifyNoMoreInteractions(clientNotificationService);
    }

    @Test
    void broadcastParticipantListNoRoomThrowsTest() {
        when(roomRepository.getById("42")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.broadcastParticipantList("42"));

        verifyNoInteractions(connectionRegistry, clientNotificationService);
    }

    @Test
    void broadcastParticipantListNoConnectionsTest() {
        String roomId = "42";
        Room room = mock(Room.class);
        when(roomRepository.getById(roomId)).thenReturn(Optional.of(room));
        when(room.getParticipantsSummary()).thenReturn(Collections.emptyList());
        when(connectionRegistry.findByRoomId(roomId)).thenReturn(Collections.emptyMap());

        service.broadcastParticipantList(roomId);

        verifyNoInteractions(clientNotificationService);
    }

    @Test
    void processStreamMapNoConnectionTest() {
        String roomId = "42";
        String participantId = "p42";
        when(connectionRegistry.findConnectionIdByRoomAndParticipant(roomId, participantId)).thenReturn(Optional.empty());

        service.processStreamMap(roomId, participantId, null);

        verifyNoInteractions(clientNotificationService);
    }

    @Test
    void processStreamMapTest() {
        String roomId = "42";
        String participantId = "p42";
        String connectionId = "c42";
        Map<String, String> streamMap = new HashMap<>();
        streamMap.put("1", "11");
        streamMap.put("2", "22");
        StreamMapMessage streamMapMessage = new StreamMapMessage(streamMap);
        when(connectionRegistry.findConnectionIdByRoomAndParticipant(roomId, participantId)).thenReturn(Optional.of(connectionId));

        service.processStreamMap(roomId, participantId, streamMap);

        verify(clientNotificationService).notify(connectionId, streamMapMessage.toJson());
    }
}