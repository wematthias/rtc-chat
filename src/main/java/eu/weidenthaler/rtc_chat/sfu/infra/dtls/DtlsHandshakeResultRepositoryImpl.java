package eu.weidenthaler.rtc_chat.sfu.infra.dtls;

import eu.weidenthaler.rtc_chat.sfu.service.DtlsHandshakeResultRepository;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DtlsHandshakeResultRepositoryImpl implements DtlsHandshakeResultRepository {

    private final Map<TransportId, DtlsHandshakeResult> resultMap;

    public DtlsHandshakeResultRepositoryImpl() {
        this.resultMap = new ConcurrentHashMap<>();
    }

    @Override
    public Optional<DtlsHandshakeResult> get(TransportId id) {
        return Optional.ofNullable(resultMap.get(id));
    }

    @Override
    public void put(TransportId id, DtlsHandshakeResult result) {
        resultMap.put(id, result);
    }
}
