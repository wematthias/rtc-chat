package eu.weidenthaler.rtc_chat.sfu.service;

import eu.weidenthaler.rtc_chat.sfu.infra.dtls.DtlsHandshakeResult;
import eu.weidenthaler.rtc_chat.sfu.valueobject.RuntimeTransportSpec;

public interface RoutingManager {

    void startRouting(String sessionId, String transportId, RuntimeTransportSpec transportSpec, DtlsHandshakeResult handshake);

    void stopRouting(String sessionId, String transportId);
}
