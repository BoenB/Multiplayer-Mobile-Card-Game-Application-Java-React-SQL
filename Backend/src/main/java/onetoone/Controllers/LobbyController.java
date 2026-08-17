package onetoone.Controllers;

import onetoone.Services.Chat.ChatSocket;
import onetoone.Services.Chat.Message;
import onetoone.Services.Chat.MessageRepository;
import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.Lobby.*;
import onetoone.Services.Persons.Person;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class LobbyController {
    @Autowired
    public LobbyRepository lobbyRepository;

    @Autowired
    public PersonRepository personRepository;

    // lobby code
    private String generateCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        Random rand = new Random();
        for (int i = 0; i < 5; i++) {
            sb.append(chars.charAt(rand.nextInt(chars.length())));
        }
        return sb.toString();
    }

    // Create lobby
    @PostMapping("/lobbies/create/{hostId}")
    public Map<String, Object> createLobby(@PathVariable int hostId) {
        Map<String, Object> response = new HashMap<>();
        Person host = personRepository.findById(hostId);
        if (host == null) {
            response.put("message", "Host not found");
            return response;
        }
        String code = generateCode();
        Lobby lobby = new Lobby(host, code);
        lobbyRepository.save(lobby);
        response.put("message", "Lobby created");
        response.put("lobbyCode", code);
        response.put("lobbyName", lobby.getName());
        response.put("host", host.getUsername());
        return response;
    }

    // Join lobby
    @PostMapping("/lobbies/join/{playerId}/{code}")
    public Map<String, Object> joinLobby(@PathVariable int playerId, @PathVariable String code) {
        Map<String, Object> response = new HashMap<>();
        Lobby lobby = lobbyRepository.findByCode(code);
        Person player = personRepository.findById(playerId);

        if (lobby == null) {
            response.put("message", "Lobby not found");
            return response;
        }
        if (!lobby.isActive()) {
            response.put("message", "Lobby closed");
            return response;
        }
        if (player == null) {
            response.put("message", "Player not found");
            return response;
        }
        if (lobby.getPlayers(personRepository).contains(player)) {
            response.put("message", "Already in lobby");
            return response;
        }
        if (lobby.getPlayers(personRepository).size() >= lobby.getMaxPlayers()) {
            response.put("message", "Lobby full");
            return response;
        }
        lobby.addPlayer(player);
        lobbyRepository.save(lobby);
        response.put("message", "Joined lobby");
        response.put("lobbyCode", code);
        response.put("playerCount", lobby.getPlayers(personRepository).size());
        return response;
    }

    // Leave lobby
    @DeleteMapping("/lobbies/{code}/leave/{playerId}")
    public Map<String, Object> leaveLobby(@PathVariable String code, @PathVariable int playerId) {
        Map<String, Object> response = new HashMap<>();
        Lobby lobby = lobbyRepository.findByCode(code);
        Person player = personRepository.findById(playerId);

        if (lobby == null || player == null) {
            response.put("message", "Lobby or player not found");
            return response;
        }

        // Remove player from lobby
        lobby.removePlayer(player);

        // Disconnect from WebSocket
        ChatSocket.disconnectUser(player.getUsername());

        if (player.getId() == lobby.getHostId()) {
            lobby.setActive(false);
            response.put("message", "Host left, lobby closed");
        } else {
            response.put("message", "Player left lobby");
        }
        lobbyRepository.save(lobby);
        return response;
    }

    //ready up
    @PostMapping("/lobbies/{code}/ready/{playerId}")
    public Map<String, Object> toggleReady(@PathVariable String code, @PathVariable int playerId) {
        Map<String, Object> response = new HashMap<>();
        Lobby lobby = lobbyRepository.findByCode(code);

        if (lobby == null) {
            response.put("message", "Lobby not found");
            return response;
        }
        if (!lobby.getPlayerIds().contains(playerId)) {
            response.put("message", "Player not in lobby");
            return response;
        }
        lobby.toggleReady(playerId);
        if (lobby.allReady()) {
            lobby.setGameStarted(true);
            response.put("message", "All players ready! Game starting...");

        } else {
            response.put("message", "Ready status updated");
        }
        lobbyRepository.save(lobby);
        response.put("readyStatus", lobby.getReadyStatus(personRepository));
        return response;
    }

    // unready
    @PostMapping("/lobbies/{code}/unready/{playerId}")
    public Map<String, Object> unready(@PathVariable String code, @PathVariable int playerId) {
        Map<String, Object> response = new HashMap<>();
        Lobby lobby = lobbyRepository.findByCode(code);

        if (lobby == null) {
            response.put("message", "Lobby not found");
            return response;
        }

        if (!lobby.getPlayerIds().contains(playerId)) {
            response.put("message", "Player not in lobby");
            return response;
        }

        lobby.unready(playerId);
        lobby.setGameStarted(false);
        lobbyRepository.save(lobby);
        response.put("message", "Player marked as not ready");
        response.put("readyStatus", lobby.getReadyStatus(personRepository));
        return response;
    }

    // Get lobby info
    @GetMapping("/lobbies/{code}")
    public Map<String, Object> getLobby(@PathVariable String code) {
        Map<String, Object> response = new HashMap<>();
        Lobby lobby = lobbyRepository.findByCode(code);

        if (lobby == null) {
            response.put("message", "Lobby not found");
            return response;
        }
        response.put("lobbyName", lobby.getName());
        response.put("lobbyCode", lobby.getCode());
        response.put("host", lobby.getHost(personRepository).getUsername());
        response.put("active", lobby.isActive());
        response.put("gameStarted", lobby.isGameStarted());
        response.put("players", lobby.getPlayers(personRepository).size());
        response.put("readyStatus", lobby.getReadyStatus(personRepository));
        return response;
    }

    // Get all lobbies
    @GetMapping("/lobbies")
    public List<Map<String, Object>> getAllLobbies() {
        List<Lobby> all = lobbyRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Lobby l : all) {
            if (l.isActive()) {
                Map<String, Object> data = new HashMap<>();
                data.put("lobbyCode", l.getCode());
                data.put("host", l.getHost(personRepository).getId());
                data.put("players", l.getPlayers(personRepository).size());
                result.add(data);
            }
        }
        return result;
    }

    // delete lobby
    @DeleteMapping("/lobbies/delete/{code}")
    public Map<String, Object> deleteLobby(@PathVariable String code) {
        Map<String, Object> response = new HashMap<>();
        Lobby lobby = lobbyRepository.findByCode(code);

        if (lobby == null) {
            response.put("message", "Lobby not found");
            return response;
        }

        lobbyRepository.delete(lobby);
        response.put("message", "Lobby deleted successfully");
        return response;
    }

    // get chat history for that lobby
    @RestController
    @RequestMapping("/chat")
    public class ChatController {

        @Autowired
        private MessageRepository msgRepo;

        // Get all messages for a lobby
        @GetMapping("/history/{lobbyCode}")
        public List<Map<String, Object>> getLobbyChatHistory(@PathVariable String lobbyCode) {
            List<Message> messages = msgRepo.findByLobbyCodeOrderBySentAsc(lobbyCode);
            List<Map<String, Object>> result = new ArrayList<>();
            for (Message m : messages) {
                Map<String, Object> msgData = new HashMap<>();
                msgData.put("username", m.getUserName());
                msgData.put("content", m.getContent());
                msgData.put("sent", m.getSent());
                result.add(msgData);
            }
            return result;
        }
    }
}
