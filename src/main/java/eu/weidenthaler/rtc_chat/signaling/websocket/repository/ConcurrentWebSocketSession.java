package eu.weidenthaler.rtc_chat.signaling.websocket.repository;

import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ConcurrentWebSocketSession {
    private final WebSocketSession webSocketSession;
    private final Lock sendLock;

    public ConcurrentWebSocketSession(WebSocketSession webSocketSession) {
        this.webSocketSession = webSocketSession;
        this.sendLock = new ReentrantLock();
    }

    public void sendMessage(WebSocketMessage<?> message) throws IOException {
        sendLock.lock();
        try {
            webSocketSession.sendMessage(message);
        } finally {
            sendLock.unlock();
        }
    }

    public boolean isOpen() {
        return webSocketSession.isOpen();
    }

    public void close() throws IOException {
        webSocketSession.close();
    }
}