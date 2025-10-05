package eu.weidenthaler.rtc_chat.sfu.service;

import eu.weidenthaler.rtc_chat.sfu.utils.SessionDescriptionProtocol;
import eu.weidenthaler.rtc_chat.sfu.valueobject.ConsumerSpec;
import eu.weidenthaler.rtc_chat.sfu.valueobject.PublicationSpec;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;

import java.util.Optional;

public interface TransportInterface {

    void createTransport(TransportId transportId);

    void createPublicationTransport(String sessionId, String endpointId, TransportId transportId, PublicationSpec publicationSpec);

    void receiveAnswer(String sessionId, String endpointId, TransportId transportId, SessionDescriptionProtocol answer);

    void transportEstablished(String sessionId, String endpointId, TransportId transportId);

    void handleDtlsHandshakeSuccessfulEvent(String sessionId, String endpointId);

    void createConsumerTransport(String sessionId, String endpointId, TransportId transportId, TransportId publicationTransportId, PublicationSpec publicationSpec, ConsumerSpec consumerSpec);

    void removePublicationTransport(String sessionId, String publicationId, String endpointId, TransportId transportId);

    void removeConsumerTransport(String sessionId, String endpointId, String consumerId, TransportId transportId);

    Optional<String> getPublicationMid(TransportId transportId, String publicationId);

    Optional<String> getConsumerMid(TransportId transportId, String consumerId);
}
