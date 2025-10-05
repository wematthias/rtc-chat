package eu.weidenthaler.rtc_chat.sfu.infra.streaming;

import eu.weidenthaler.rtc_chat.sfu.infra.dtls.DtlsHandshakeResult;
import eu.weidenthaler.rtc_chat.sfu.valueobject.ComponentDirection;
import eu.weidenthaler.rtc_chat.sfu.valueobject.RuntimeComponentSpec;
import eu.weidenthaler.rtc_chat.sfu.valueobject.RuntimeTransportSpec;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ReaderFactory {
    public Reader create(String id, RuntimeTransportSpec transportSpec, DtlsHandshakeResult handshake) {
        List<RuntimeComponentSpec> recvComponents = transportSpec.components().stream().filter(comp -> comp.direction().equals(ComponentDirection.RECEIVE)).toList();
        for (RuntimeComponentSpec component : recvComponents) {
            if (component.remoteSsrc().isEmpty()) {
                throw new IllegalStateException("ReaderFactory: A RuntimeComponentSpec has no remote ssrc");
            }
        }
        List<Integer> ssrcList = recvComponents.stream().filter(c -> c.remoteSsrc().isPresent()).map(comp -> comp.remoteSsrc().get()).toList();
        return new Reader(
                id,
                "reader-" + id,
                ssrcList,
                handshake.getKey().clientWriteKey(),
                handshake.getKey().clientWriteSalt(),
                handshake.getSocket(),
                handshake.getProfile().createSrtpPolicy()
        );
    }
}
