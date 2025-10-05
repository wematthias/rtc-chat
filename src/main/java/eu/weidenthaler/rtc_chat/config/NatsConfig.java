package eu.weidenthaler.rtc_chat.config;

import io.nats.client.Connection;
import io.nats.client.Dispatcher;
import io.nats.client.Nats;
import io.nats.client.Options;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class NatsConfig {

    @Value("${nats.server.uri}")
    private String natsServerUri;

    private final static Logger logger = LogManager.getLogger(NatsConfig.class);

    @Bean(name = "natsConnection", destroyMethod = "close")
    public Connection natsConnection() throws IOException, InterruptedException {
        return Nats.connect(natsOptions());
    }

    private Options natsOptions() {
        return new Options.Builder().server(natsServerUri)
                .connectionListener((_, event) -> logger.debug("Nats connection event: " + event))
                .build();
    }

    @Bean
    public Dispatcher dispatcher(Connection natsConnection) {
        return natsConnection.createDispatcher();
    }
}
