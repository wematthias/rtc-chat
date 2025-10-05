package eu.weidenthaler.rtc_chat.sfu.valueobject;

public record PublicationSpec(
        String sessionId,
        String publicationId,
        String publisherEndpointId,
        String type
) {}
