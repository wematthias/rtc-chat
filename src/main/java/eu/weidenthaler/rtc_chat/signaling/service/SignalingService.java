package eu.weidenthaler.rtc_chat.signaling.service;

import eu.weidenthaler.rtc_chat.shared.event.*;
import eu.weidenthaler.rtc_chat.signaling.entity.RoomRepository;
import eu.weidenthaler.rtc_chat.signaling.entity.Room;
import eu.weidenthaler.rtc_chat.signaling.entity.RoomFactory;
import eu.weidenthaler.rtc_chat.signaling.event.application.*;
import eu.weidenthaler.rtc_chat.signaling.event.domain.*;
import eu.weidenthaler.rtc_chat.signaling.messages.ParticipantListMessage;
import eu.weidenthaler.rtc_chat.signaling.messages.StreamMapMessage;
import eu.weidenthaler.rtc_chat.signaling.messages.TurnCredentialMessage;
import eu.weidenthaler.rtc_chat.signaling.valueobject.ParticipantSummary;
import eu.weidenthaler.rtc_chat.signaling.websocket.outbound.ClientNotificationService;
import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConnectionInfo;
import eu.weidenthaler.rtc_chat.signaling.websocket.repository.ConnectionRegistry;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SignalingService {

    private final RoomRepository roomRepository;
    private final RoomFactory roomFactory;
    private final EventPublisher eventPublisher;
    private final ClientNotificationService clientNotificationService;
    private final ConnectionRegistry connectionRegistry;

    public SignalingService(RoomRepository roomRepository, RoomFactory roomFactory, EventPublisher eventPublisher, ClientNotificationService clientNotificationService, ConnectionRegistry connectionRegistry) {
        this.roomRepository = roomRepository;
        this.roomFactory = roomFactory;
        this.eventPublisher = eventPublisher;
        this.clientNotificationService = clientNotificationService;
        this.connectionRegistry = connectionRegistry;
    }

    public void joinRoom(String connectionId, String roomId) {
        Optional<ConnectionInfo> connectionInfo = connectionRegistry.getById(connectionId);
        if (connectionInfo.isPresent() && connectionInfo.get().roomId() != null) {
            return;
        }
        Optional<Room> optionalRoom = roomRepository.getById(roomId);
        Room room = optionalRoom.orElseGet(() -> roomFactory.createRoom(roomId));
        String participantId = room.join();
        roomRepository.save(roomId, room);
        if (participantId != null) {
            connectionRegistry.addRoomAndParticipant(connectionId, roomId, participantId);
        }

        for (DomainEvent event : room.pullDomainEvents()) {
            eventPublisher.publishDomainEvent(event);
            if (event instanceof RoomCreatedEvent roomCreatedEvent) {
                eventPublisher.publishApplicationEvent(new CreateRoomCommand(roomCreatedEvent.room()));
            }
            if (event instanceof JoinedEvent joinedEvent) {
                eventPublisher.publishApplicationEvent(new JoinRoomCommand(joinedEvent.room(), joinedEvent.newParticipant()));
            }
        }
    }

    public void leaveRoom(String connectionId) {
        Optional<ConnectionInfo> connectionInfo = connectionRegistry.getById(connectionId);
        if (connectionInfo.isEmpty() || connectionInfo.get().roomId() == null) return;
        String participantId = connectionInfo.get().participantId();
        String roomId = connectionInfo.get().roomId();
        Optional<Room> optionalRoom = roomRepository.getById(roomId);
        if (optionalRoom.isPresent()) {
            Room room = optionalRoom.get();
            room.leave(participantId);
            roomRepository.save(roomId, room);
            for (DomainEvent event : room.pullDomainEvents()) {
                eventPublisher.publishDomainEvent(event);
                if (event instanceof RoomEmptiedEvent) {
                    roomRepository.remove(roomId);
                    eventPublisher.publishApplicationEvent(new RoomDeletedEvent(roomId));
                }
            }
        }
    }

    public void receiveAnswer(String connectionId, String content) {
        Optional<ConnectionInfo> connectionInfo = connectionRegistry.getById(connectionId);
        if (connectionInfo.isEmpty() || connectionInfo.get().roomId() == null) return;
        String participantId = connectionInfo.get().participantId();
        String roomId = connectionInfo.get().roomId();

        Optional<Room> optionalRoom = roomRepository.getById(roomId);
        if (optionalRoom.isPresent()) {
            Room room = optionalRoom.get();
            room.receiveAnswer(participantId);
            roomRepository.save(roomId, room);
            for (DomainEvent event : room.pullDomainEvents()) {
                eventPublisher.publishDomainEvent(event);
                if (event instanceof AnswerReceivedEvent answerReceivedEvent) {
                    eventPublisher.publishApplicationEvent(new ProcessAnswerCommand(roomId, answerReceivedEvent.participantId(), content));
                }
            }
        }
    }

    public void processCreatedOffer(String roomId, String participantId, String content) {
        Optional<String> optionalConnectionId = connectionRegistry.findConnectionIdByRoomAndParticipant(roomId, participantId);
        if (optionalConnectionId.isEmpty()) return;
        String connectionId = optionalConnectionId.get();

        Optional<Room> optionalRoom = roomRepository.getById(roomId);
        if (optionalRoom.isPresent()) {
            Room room = optionalRoom.get();
            room.receiveOffer(participantId);
            roomRepository.save(roomId, room);
            for (DomainEvent event : room.pullDomainEvents()) {
                eventPublisher.publishDomainEvent(event);
                if (event instanceof OfferReceivedEvent offerReceivedEvent) {
                    eventPublisher.publishApplicationEvent(new NotifyClientOfferCommand(connectionId, content));
                }
            }
        }
    }

    public void processTurnCredential(String roomId, String participantId, String content) {
         Optional<String> optionalConnectionId = connectionRegistry.findConnectionIdByRoomAndParticipant(roomId, participantId);
         if (optionalConnectionId.isEmpty()) return;
         String connectionId = optionalConnectionId.get();
         clientNotificationService.notify(connectionId, new TurnCredentialMessage(content).toJson());
    }

    private void publishNewEvents(Room room) {
        List<DomainEvent> events = room.pullDomainEvents();
        for (DomainEvent event : events) {
            eventPublisher.publishDomainEvent(event);
        }
    }

    public void addStream(String connectionId) {
        Optional<ConnectionInfo> connectionInfo = connectionRegistry.getById(connectionId);
        if (connectionInfo.isEmpty() || connectionInfo.get().roomId() == null) return;
        String participantId = connectionInfo.get().participantId();
        String roomId = connectionInfo.get().roomId();

        Optional<Room> optionalRoom = roomRepository.getById(roomId);
        if (optionalRoom.isPresent()) {
            Room room = optionalRoom.get();
            room.addStream(participantId);
            roomRepository.save(roomId, room);
            for (DomainEvent event : room.pullDomainEvents()) {
                eventPublisher.publishDomainEvent(event);
                if (event instanceof AddStreamEvent addStreamEvent) {
                    eventPublisher.publishApplicationEvent(new AddStreamCommand(roomId, addStreamEvent.participantId(), addStreamEvent.participants()));
                }
            }
        }
    }

    public void broadcastParticipantList(String roomId) {
        Room room = roomRepository.getById(roomId).orElseThrow();
        List<ParticipantSummary> participantSummaries = room.getParticipantsSummary();
        Map<String, ConnectionInfo> connectionInfos = connectionRegistry.findByRoomId(roomId);
        for (Map.Entry<String, ConnectionInfo> connection : connectionInfos.entrySet()) {
            clientNotificationService.notify(connection.getKey(), new ParticipantListMessage(connection.getValue().participantId(), participantSummaries).toJson());
        }
    }

    public void processStreamMap(String roomId, String participantId, Map<String, String> streamMap) {
        Optional<String> optionalConnectionId = connectionRegistry.findConnectionIdByRoomAndParticipant(roomId, participantId);
        if (optionalConnectionId.isEmpty()) return;
        String connectionId = optionalConnectionId.get();
        clientNotificationService.notify(connectionId, new StreamMapMessage(streamMap).toJson());
    }
}
