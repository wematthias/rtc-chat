package eu.weidenthaler.rtc_chat.signaling.valueobject;

public record ParticipantSummary(
        String id,
        String name,
        String state
) {}
