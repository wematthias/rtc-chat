package eu.weidenthaler.rtc_chat.sfu.infra.ice;

import eu.weidenthaler.rtc_chat.sfu.event.integration.TransportEstablishedEvent;
import eu.weidenthaler.rtc_chat.sfu.service.IceTransportInterface;
import eu.weidenthaler.rtc_chat.sfu.utils.ApplyAnswerUtil;
import eu.weidenthaler.rtc_chat.sfu.utils.SdpCreationUtil;
import eu.weidenthaler.rtc_chat.sfu.utils.SessionDescriptionProtocol;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportId;
import eu.weidenthaler.rtc_chat.sfu.valueobject.TransportSpec;
import eu.weidenthaler.rtc_chat.shared.event.EventPublisher;
import eu.weidenthaler.rtc_chat.shared.event.SendTurnCredentialCommand;
import org.ice4j.ice.IceProcessingState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

import static java.time.temporal.ChronoUnit.SECONDS;

@Component
public class IceTransportImpl implements IceTransportInterface {

    @Value("${turn.server.credential.api}")
    private String turnCredentialApi;

    private final ConnectionAgentFactory connectionAgentFactory;
    private final AgentRepository agentRepository;
    private final int port;
    private final int portCount;
    private final EventPublisher eventPublisher;

    private IceTransportImpl(ConnectionAgentFactory connectionAgentFactory, AgentRepository agentRepository, EventPublisher eventPublisher) {
        this.connectionAgentFactory = connectionAgentFactory;
        this.agentRepository = agentRepository;
        this.eventPublisher = eventPublisher;
        port = 3333;
        portCount = 100;
    }

    @Override
    public void createTransport(TransportId id) {
        String certificateNameSuffix = id.sessionId() + "-" + id.endpointId();
        ConnectionAgent agent = connectionAgentFactory.create(certificateNameSuffix);
        String turnCredentials = getTurnConfig(certificateNameSuffix);
        eventPublisher.publishApplicationEvent(new SendTurnCredentialCommand(id.sessionId(), id.endpointId(), turnCredentials));
        agent.setupStream(port, portCount);

        agent.addStateChangeListener(event -> {
            IceProcessingState oldState = (IceProcessingState) event.getOldValue();
            IceProcessingState newState = (IceProcessingState) event.getNewValue();
            if (newState.isEstablished() && newState.equals(IceProcessingState.COMPLETED)) {
                eventPublisher.publishApplicationEvent(new TransportEstablishedEvent(id));
            }
        });
        agentRepository.save(id, agent);
    }

    @Override
    public String getOffer(TransportId transportId, TransportSpec transportSpec) {
        Optional<ConnectionAgent> optionalAgent = agentRepository.findById(transportId);
        if (optionalAgent.isEmpty()) return null;
        ConnectionAgent agent = optionalAgent.get();

        return SdpCreationUtil.createSdp(agent, transportSpec);
    }

    @Override
    public void applyAnswer(TransportId transportId, SessionDescriptionProtocol answer) {
        Optional<ConnectionAgent> optionalAgent = agentRepository.findById(transportId);
        if (optionalAgent.isEmpty()) return;
        ConnectionAgent agent = optionalAgent.get();

        ApplyAnswerUtil.applyAnswer(answer, agent);
        agent.startConnectiviyEstablishment();
    }

    private String getTurnConfig(String userName) {
        String turnUri = "http://" + turnCredentialApi + "/ice?service=turn&username=" + userName;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(turnUri))
                    .timeout(Duration.of(5, SECONDS))
                    .GET()
                    .build();
            HttpResponse<String> response;
            try (HttpClient client = HttpClient.newHttpClient()) {
                response = client.send(request, HttpResponse.BodyHandlers.ofString());
            }
            return response.body();
        } catch (URISyntaxException | IOException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
