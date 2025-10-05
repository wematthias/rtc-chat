package eu.weidenthaler.rtc_chat.sfu.service;

import eu.weidenthaler.rtc_chat.sfu.infra.dtls.DtlsHandshakeResult;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;

import java.util.Optional;

public interface DtlsHandshakeResultRepository {

    Optional<DtlsHandshakeResult> get(TransportId id);

    void put(TransportId id, DtlsHandshakeResult result);
}
