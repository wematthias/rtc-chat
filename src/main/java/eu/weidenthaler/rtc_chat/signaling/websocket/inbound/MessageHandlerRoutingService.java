package eu.weidenthaler.rtc_chat.signaling.websocket.inbound;

import eu.weidenthaler.rtc_chat.signaling.messages.MessageHandler;
import eu.weidenthaler.rtc_chat.signaling.messages.SignalingMessage;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MessageHandlerRoutingService {
    private final Map<String, MessageHandler> typeHandlerMap;

    private MessageHandlerRoutingService(List<MessageHandler> handlers) {
        typeHandlerMap = new HashMap<>();
        for (MessageHandler handler : handlers) {
            if (handler.getType() != null) {
                typeHandlerMap.put(handler.getType(), handler);
            }
        }
    }

    public Optional<MessageHandler> getMessageHandler(SignalingMessage message) {
        return Optional.ofNullable(typeHandlerMap.get(message.getType()));
    }
}
