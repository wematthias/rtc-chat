package eu.weidenthaler.rtc_chat.config;

import eu.weidenthaler.rtc_chat.signaling.websocket.inbound.WebSocketEndpoint;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebsocketConfig implements WebSocketConfigurer {

    private final WebSocketEndpoint webSocketEndpoint;

    public WebsocketConfig(WebSocketEndpoint webSocketEndpoint) {
        this.webSocketEndpoint = webSocketEndpoint;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry)
    {
        registry.addHandler(webSocketEndpoint, "/chat/event").setAllowedOrigins("*");
    }
}
