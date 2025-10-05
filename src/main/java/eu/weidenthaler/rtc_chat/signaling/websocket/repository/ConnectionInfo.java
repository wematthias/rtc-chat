package eu.weidenthaler.rtc_chat.signaling.websocket.repository;

public record ConnectionInfo(
        ConcurrentWebSocketSession session,
        String roomId,
        String participantId
) {
    public ConnectionInfo(ConcurrentWebSocketSession session) {
        this(session, null, null);
    }

    public ConnectionInfo addRoomAndParticipant(String roomId, String participantId) {
        return new ConnectionInfo(session, roomId, participantId);
    }
}
