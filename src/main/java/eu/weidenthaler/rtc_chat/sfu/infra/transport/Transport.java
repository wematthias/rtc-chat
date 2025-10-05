package eu.weidenthaler.rtc_chat.sfu.infra.transport;

import eu.weidenthaler.rtc_chat.sfu.utils.MediaStream;
import eu.weidenthaler.rtc_chat.sfu.utils.SessionDescriptionProtocol;
import eu.weidenthaler.rtc_chat.sfu.valueobject.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class Transport {
    @Getter
    private final TransportId id;
    private String state;
    @Getter
    @Setter
    private boolean isEstablished;
    private final Map<String, TransportComponent> components;
    private final AtomicInteger runningComponentId;
    private final AtomicInteger runningSsrc;
    private final long sdpSessionId;
    private final AtomicInteger sdpSessionVersion;
    private final Map<String, String> publicationMids;
    private final Map<String, String> consumerMids;

    public Transport(TransportId id) {
        this.id = id;
        this.state = "idle";
        this.isEstablished = false;
        this.components = new ConcurrentHashMap<>();
        this.runningComponentId = new AtomicInteger(1);
        this.runningSsrc = new AtomicInteger(1);
        this.publicationMids = new ConcurrentHashMap<>();
        this.consumerMids = new ConcurrentHashMap<>();
        // TODO using NTP timestamp is recommended (RTC 2327)
        sdpSessionId = 0L;
        sdpSessionVersion = new AtomicInteger(0);
    }

    public String addPublicationComponent(String publicationId, String type) {
        String mid = String.valueOf(runningComponentId.getAndIncrement());
        CodecFormat codecFormat = createCodecFormat(type);
        components.put(mid, new TransportComponent(id, new LocalComponentSpec(new ComponentId(mid), mid, ComponentDirection.RECEIVE, List.of(codecFormat), Optional.empty(), Optional.empty(), Optional.empty(), null)));
        publicationMids.put(publicationId, mid);
        sdpSessionVersion.getAndIncrement();
        return mid;
    }

    public void removeComponent(String mid) {
        components.remove(mid);
        sdpSessionVersion.getAndIncrement();
    }

    public String addConsumerComponent(String consumerId, String type, CodecFormat negotiatedCodec, int remoteSsrc) {
        String mid = String.valueOf(runningComponentId.getAndIncrement());
        int localSsrc = runningSsrc.getAndIncrement();
        components.put(mid, new TransportComponent(id,
                new LocalComponentSpec(
                        new ComponentId(mid),
                        mid,
                        ComponentDirection.SEND,
                        List.of(negotiatedCodec),
                        Optional.empty(),
                        Optional.of(localSsrc),
                        Optional.of(remoteSsrc),
                        null)));
        consumerMids.put(consumerId, mid);
        sdpSessionVersion.getAndIncrement();
        return mid;
    }

    public TransportSpec getTransportSpec() {
        List<LocalComponentSpec> componentSpecs = components.values().stream().map(TransportComponent::localSpec).toList();
        return new TransportSpec(getTransportMetadata(), getBundleGroup(), componentSpecs);
    }

    public RuntimeTransportSpec toRuntimeSpec() {
        List<RuntimeComponentSpec> runtimeComponents = components.values().stream()
                .map(tc -> {
                    if (tc.localSpec().negotiatedCodec().isEmpty()) {
                        throw new IllegalStateException(
                                "Cannot build runtime spec without negotiated codec for " + tc.localSpec().localMid()
                        );
                    }

                    Optional<Integer> localSsrc = tc.localSpec().localSsrc();
                    Optional<Integer> remoteSsrc = tc.localSpec().remoteSsrc();
                    Optional<String> remoteMsid = tc.localSpec().msid();


                    if (tc.isSend() && localSsrc.isEmpty()) {
                        throw new IllegalStateException("Missing local SSRC for send component " + tc.localSpec().localMid());
                    }
                    if (tc.isRecv() && remoteSsrc.isEmpty()) {
                        throw new IllegalStateException("Missing remote SSRC for recv component " + tc.localSpec().localMid());
                    }

                    return new RuntimeComponentSpec(
                            tc.localSpec().componentId(),
                            tc.localSpec().localMid(),
                            tc.localSpec().direction(),
                            tc.localSpec().negotiatedCodec().get(),
                            localSsrc,
                            remoteSsrc,
                            remoteMsid
                    );
                })
                .toList();
        return new RuntimeTransportSpec(runtimeComponents);
    }

    private CodecFormat createCodecFormat(String type) {
        if (type.equals("video")) return new CodecFormat(100, "VP8/90000");
        else return new CodecFormat(100, "opus/48000/2");
    }

    private BundleGroup getBundleGroup() {
        // all streams belong to the same bundle
        return new BundleGroup(components.values().stream().map(c -> c.localSpec().localMid()).collect(Collectors.toSet()));
    }

    private TransportMetadata getTransportMetadata() {
        return new TransportMetadata(sdpSessionId, sdpSessionVersion.get());
    }

    public void applySdpAnswer(SessionDescriptionProtocol answer) {
        components.replaceAll((mid, component) -> {
            Optional<MediaStream> maybeAnswerStream = answer.getStreamById(mid);
            if (maybeAnswerStream.isEmpty()) {
                return component;
            }
            MediaStream answerStream = maybeAnswerStream.get();

            Optional<CodecFormat> negotiatedCodec = component.localSpec().offeredCodecs()
                    .stream()
                    .filter(codec -> codec.payloadType() == answerStream.getFormats().getFirst().getId())
                    .findFirst();

            if (component.isSend()) {
                return negotiatedCodec
                        .map(codec -> component.withLocalSpec(
                                component.localSpec().withNegotiatedCodec(codec)
                        ))
                        .orElse(component);

            } else if (component.isRecv()) {
                if (negotiatedCodec.isEmpty()) {
                    return component; // Cannot sync without codec
                }

                return component
                        .withLocalSpec(component.localSpec()
                                .withNegotiatedCodec(negotiatedCodec.get())
                                .withRemoteSsrc(Integer.parseUnsignedInt(answerStream.getSsrc()))
                                //.withMsid(answerStream.getMsid())
                        );
                        //.withSourceInfo(srcInfo);
            }

            return component;
        });
    }

    public Optional<String> getMidForPublication(String publicationId) {
        return Optional.ofNullable(publicationMids.get(publicationId));
    }

    public Optional<String> getPublicationForMid(String mid) {
        return publicationMids.entrySet().stream().filter(e -> e.getValue().equals(mid)).map(Map.Entry::getKey).findFirst();
    }

    public Optional<String> getMidForConsumer(String consumerId) {
        return Optional.ofNullable(consumerMids.get(consumerId));
    }

    public Optional<String> getConsumerForMid(String mid) {
        return consumerMids.entrySet().stream().filter(e -> e.getValue().equals(mid)).map(Map.Entry::getKey).findFirst();
    }

    public boolean needsPreparation() {
        return !isEstablished;
    }

    public Optional<TransportComponent> getComponentByMid(String mid) {
        return Optional.ofNullable(components.get(mid));
    }
}
