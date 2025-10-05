package eu.weidenthaler.rtc_chat.sfu.infra.streaming;

import eu.weidenthaler.rtc_chat.sfu.infra.dtls.DtlsHandshakeResult;
import eu.weidenthaler.rtc_chat.sfu.valueobject.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class WriterFactory {

    private final static Logger logger = LogManager.getLogger(WriterFactory.class);

    public Writer create(String id, RuntimeTransportSpec transportSpec, DtlsHandshakeResult handshake) {
        Set<RuntimeComponentSpec> sendComponents = transportSpec.components().stream().filter(comp -> comp.direction().equals(ComponentDirection.SEND)).collect(Collectors.toSet());
        for (RuntimeComponentSpec component : sendComponents) {
            if (component.remoteSsrc().isEmpty()) {
                throw new IllegalStateException("Writer Factory: A RuntimeComponentSpec has no remote ssrc");
            }
            if (component.localSsrc().isEmpty()) {
                throw new IllegalStateException("Writer Factory: A RuntimeComponentSpec has no local ssrc");
            }
        }
        Map<Integer, Integer> ssrcMap = new HashMap<>();
        for (RuntimeComponentSpec component : sendComponents) {
            if (component.remoteSsrc().isEmpty()) {
                logger.error("RuntimeComponentSpec has no remote ssrc, component=" + component);
            }
            if (component.localSsrc().isEmpty()) {
                logger.error("RuntimeComponentSpec has no local ssrc, component=" + component);
            }
            ssrcMap.put(component.remoteSsrc().get(), component.localSsrc().get());
        }
        logger.trace("Create writer id=" + id + ", ssrcMap=" + ssrcMap);
        return new Writer(
                id,
                "writer-" + id,
                ssrcMap,
                handshake.getKey().serverWriteKey(),
                handshake.getKey().serverWriteSalt(),
                handshake.getSocket(),
                handshake.getProfile().createSrtpPolicy()
        );
    }
}