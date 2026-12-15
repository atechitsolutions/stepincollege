package com.stepincollege.consultation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConsultationChatHandler extends TextWebSocketHandler {
    private final ConcurrentHashMap<String, Set<WebSocketSession>> conversations = new ConcurrentHashMap<>();
    private final ConsultationService consultations;
    private final ObjectMapper json;

    public ConsultationChatHandler(ConsultationService consultations, ObjectMapper json) { this.consultations=consultations; this.json=json; }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String id=(String)session.getAttributes().get("consultationId");
        conversations.computeIfAbsent(id, ignored -> ConcurrentHashMap.newKeySet()).add(session);
        broadcast(id, json.createObjectNode().put("type","presence").put("connected",true).put("userId",(Long)session.getAttributes().get("userId")));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String id=(String)session.getAttributes().get("consultationId");
        Long userId=(Long)session.getAttributes().get("userId");
        JsonNode input;
        try { input=json.readTree(message.getPayload()); }
        catch (Exception e) { send(session, json.createObjectNode().put("type","error").put("error","invalid_message")); return; }
        String type=input.path("type").asText();
        switch (type) {
            case "message" -> {
                var saved=consultations.saveMessage(id,userId,input.path("clientMessageId").asText(),input.path("body").asText());
                var event=json.createObjectNode().put("type","message"); event.set("message",json.valueToTree(saved)); broadcast(id,event);
            }
            case "typing" -> {
                var event=json.createObjectNode().put("type","typing").put("userId",userId).put("active",input.path("active").asBoolean());
                broadcastOthers(id,session,event);
            }
            case "read" -> {
                long messageId=input.path("messageId").asLong(-1);
                if (messageId<1) { send(session,json.createObjectNode().put("type","error").put("error","message_id_required")); return; }
                consultations.markRead(id,userId,messageId);
                broadcastOthers(id,session,json.createObjectNode().put("type","read").put("messageId",messageId).put("userId",userId));
            }
            default -> send(session,json.createObjectNode().put("type","error").put("error","unknown_message_type"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String id=(String)session.getAttributes().get("consultationId");
        Set<WebSocketSession> members=conversations.get(id);
        if (members!=null) { members.remove(session); if(members.isEmpty()) conversations.remove(id,members); }
        broadcast(id,json.createObjectNode().put("type","presence").put("connected",false).put("userId",(Long)session.getAttributes().get("userId")));
    }

    private void broadcast(String id, JsonNode payload) { broadcastTo(id,null,payload); }
    private void broadcastOthers(String id, WebSocketSession excluded, JsonNode payload) { broadcastTo(id,excluded,payload); }
    private void broadcastTo(String id, WebSocketSession excluded, JsonNode payload) {
        Set<WebSocketSession> members=conversations.getOrDefault(id,Set.of());
        String text=payload.toString();
        for(WebSocketSession client:members) if(client!=excluded&&client.isOpen()) try { synchronized(client) { client.sendMessage(new TextMessage(text)); } } catch(Exception ignored) { }
    }
    private void send(WebSocketSession client, JsonNode payload) throws Exception { if(client.isOpen()) synchronized(client){client.sendMessage(new TextMessage(payload.toString()));} }
}
