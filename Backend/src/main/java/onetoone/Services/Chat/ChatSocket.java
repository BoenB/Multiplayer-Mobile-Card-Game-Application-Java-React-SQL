package onetoone.Services.Chat;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import onetoone.Services.Lobby.Lobby;
import onetoone.Services.Lobby.LobbyRepository;
import onetoone.Services.Persons.PersonRepository;

@Controller
@ServerEndpoint(value = "/chat/{lobbyCode}/{username}")
public class ChatSocket {

    private static MessageRepository msgRepo;
    private static LobbyRepository lobbyRepo;
    private static PersonRepository personRepo;

    @Autowired
    public void setMessageRepository(MessageRepository repo) { msgRepo = repo; }

    @Autowired
    public void setLobbyRepository(LobbyRepository repo) { lobbyRepo = repo; }

    @Autowired
    public void setPersonRepository(PersonRepository repo) { personRepo = repo; }

    // Mapping lobbyCode -> (session -> username)
    public static Map<String, Map<Session, String>> lobbySessions = new HashMap<>();

    private final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

    @OnOpen
    public void onOpen(Session session,
                       @PathParam("username") String username,
                       @PathParam("lobbyCode") String lobbyCode) throws IOException {

        Lobby lobby = lobbyRepo.findByCode(lobbyCode);
        if (lobby == null || !lobby.isActive()) {
            session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "Lobby does not exist"));
            return;
        }

        // Only allow users in the lobby
        boolean inLobby = lobby.getPlayerIds().contains(personRepo.findByUsername(username).getId());
        if (!inLobby) {
            session.close(new CloseReason(CloseReason.CloseCodes.CANNOT_ACCEPT, "You are not in this lobby"));
            return;
        }

        lobbySessions.putIfAbsent(lobbyCode, new HashMap<>());
        lobbySessions.get(lobbyCode).put(session, username);

        logger.info(username + " joined lobby " + lobbyCode);

        // Send chat history for this lobby
        sendMessageToSession(session, getChatHistory(lobbyCode));

        // Broadcast join message
        broadcast(lobbyCode, formatSystemMessage(username + " has joined the lobby"));
    }

    @OnMessage
    public void onMessage(Session session,
                          @PathParam("lobbyCode") String lobbyCode,
                          String message) {

        Map<Session, String> sessions = lobbySessions.get(lobbyCode);
        if (sessions == null || !sessions.containsKey(session)) return;

        String username = sessions.get(session);

        // Save message with lobbyCode
        msgRepo.save(new Message(username, lobbyCode, message));

        // Broadcast with timestamp
        String timestampedMsg = formatUserMessage(username, message);
        broadcast(lobbyCode, timestampedMsg);
    }

    @OnClose
    public void onClose(Session session, @PathParam("lobbyCode") String lobbyCode) {
        Map<Session, String> sessions = lobbySessions.get(lobbyCode);
        if (sessions == null) return;

        String username = sessions.remove(session);
        if (username != null) {
            broadcast(lobbyCode, formatSystemMessage(username + " has left the lobby"));
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("WebSocket error", throwable);
    }

    private void sendMessageToSession(Session session, String message) {
        try { session.getBasicRemote().sendText(message); }
        catch (IOException e) { logger.error("Send message failed", e); }
    }

    private void broadcast(String lobbyCode, String message) {
        Map<Session, String> sessions = lobbySessions.getOrDefault(lobbyCode, Collections.emptyMap());
        sessions.keySet().forEach(s -> sendMessageToSession(s, message));
    }

    private String getChatHistory(String lobbyCode) {
        List<Message> messages = msgRepo.findByLobbyCodeOrderBySentAsc(lobbyCode);
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");
        for (Message m : messages) {
            sb.append("[").append(dtf.format(m.getSent().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime()))
                    .append("] ").append(m.getUserName()).append(": ").append(m.getContent()).append("\n");
        }
        return sb.toString();
    }

    public String formatSystemMessage(String message) {
        return "[SYSTEM] " + message;
    }

    public String formatUserMessage(String username, String message) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return "[" + time + "] " + username + ": " + message;
    }

    // Auto-disconnect user from all lobbies
    public static void disconnectUser(String username) {
        for (String lobbyCode : lobbySessions.keySet()) {
            Map<Session, String> sessions = lobbySessions.get(lobbyCode);
            sessions.entrySet().removeIf(e -> {
                if (e.getValue().equals(username)) {
                    try { e.getKey().close(); } catch (IOException ex) { ex.printStackTrace(); }
                    return true;
                }
                return false;
            });
        }
    }
}