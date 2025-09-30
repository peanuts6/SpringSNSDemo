package com.xqy.snsdemo.im.handler;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class IMWebSocketHandler extends TextWebSocketHandler {
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final KafkaTemplate<String, String> kafka;

    public IMWebSocketHandler(KafkaTemplate<String,String> kafka){ this.kafka = kafka; }

    @Override
    public void afterConnectionEstablished(WebSocketSession session){
        String uid = session.getHandshakeHeaders().getFirst("X-User-Id");
        if(uid!=null) sessions.put(uid, session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();

        kafka.send("kafka-topic", payload);

        String to = extractTo(payload);
        WebSocketSession target = sessions.get(to);
        if(target!=null && target.isOpen()) target.sendMessage(new TextMessage(payload));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status){
        String uid = session.getHandshakeHeaders().getFirst("X-User-Id");
        if(uid!=null) sessions.remove(uid);
    }

    private String extractTo(String payload){
        // naive parse: production use Jackson
        // production use Jackson to parse JSON
        if(payload.contains("\"toUserId\":")) {
            int i = payload.indexOf("\"toUserId\":");
            int s = payload.indexOf("\"", i+12);
            int e = payload.indexOf("\"", s+1);
            return payload.substring(s+1,e);
        }
        return null;
    }

}
