package com.vora.websocket;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

@Component
public class NoteStatusWebSocketHandler extends TextWebSocketHandler {
    private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) { sessions.add(session); }

    public void broadcastStatus(String message) {
        for (WebSocketSession session : sessions) {
            try { if (session.isOpen()) session.sendMessage(new TextMessage(message)); }
            catch (IOException ignored) {}
        }
    }
}