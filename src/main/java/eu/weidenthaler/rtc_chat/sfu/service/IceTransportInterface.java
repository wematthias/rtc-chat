package eu.weidenthaler.rtc_chat.sfu.service;

import eu.weidenthaler.rtc_chat.sfu.utils.SessionDescriptionProtocol;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportSpec;

public interface IceTransportInterface {

    void createTransport(TransportId id);

    String getOffer(TransportId transportId, TransportSpec transportSpec);

    void applyAnswer(TransportId transportId, SessionDescriptionProtocol answer);
}
