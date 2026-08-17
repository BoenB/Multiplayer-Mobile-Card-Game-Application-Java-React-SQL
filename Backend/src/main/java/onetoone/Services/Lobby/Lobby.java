package onetoone.Services.Lobby;

import jakarta.persistence.*;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

@Entity
public class Lobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String code;
    private String name;
    private int maxPlayers = 4;
    private boolean active = true;
    private boolean gameStarted = false;

    @Transient
    @Autowired
    private PersonRepository personRepository;

    private int hostId;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Integer> playerIds = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Integer> readyPlayerIds = new ArrayList<>();

    public Lobby() {}
    public Lobby(Person host, String code) {
        this.hostId = host.getId();
        this.code = code;
        this.name = host.getUsername() + "'s Lobby";
        this.playerIds.add(host.getId());
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isGameStarted() { return gameStarted; }
    public void setGameStarted(boolean gameStarted) { this.gameStarted = gameStarted; }
    public int getHostId() { return hostId; }
    public List<Integer> getPlayerIds() { return playerIds; }
    public List<Integer> getReadyPlayerIds() { return readyPlayerIds; }

    public boolean addPlayer(Person player) {
        if (playerIds.size() >= maxPlayers || playerIds.contains(player.getId())) return false;
        playerIds.add(player.getId());
        return true;
    }

    public void removePlayer(Person player) {
        playerIds.remove(Integer.valueOf(player.getId()));
        readyPlayerIds.remove(Integer.valueOf(player.getId()));
    }

    public boolean isHost(Person player) {
        return player.getId() == hostId;
    }

    public void toggleReady(int playerId) {
        if (readyPlayerIds.contains(playerId)) {
            readyPlayerIds.remove(Integer.valueOf(playerId));
        } else if (playerIds.contains(playerId)) {
            readyPlayerIds.add(playerId);
        }
    }

    public void unready(int playerId) {
        readyPlayerIds.remove(Integer.valueOf(playerId));
    }

    public boolean allReady() {
        return playerIds.size() == maxPlayers && readyPlayerIds.size() == maxPlayers;
    }

    public List<Map<String, Object>> getReadyStatus(PersonRepository personRepo) {
        List<Map<String, Object>> statusList = new ArrayList<>();
        for (int pid : playerIds) {
            Person p = personRepo.findById(pid);
            if (p != null) {
                Map<String, Object> info = new HashMap<>();
                info.put("id", pid);
                info.put("username", p.getUsername());
                info.put("ready", readyPlayerIds.contains(pid));
                statusList.add(info);
            }
        }
        return statusList;
    }

    public List<Person> getPlayers(PersonRepository personRepo) {
        List<Person> players = new ArrayList<>();
        for (int pid : playerIds) {
            Person p = personRepo.findById(pid);
            if (p != null) players.add(p);
        }
        return players;
    }

    public Person getHost(PersonRepository personRepo) {
        return personRepo.findById(hostId);
    }

}
