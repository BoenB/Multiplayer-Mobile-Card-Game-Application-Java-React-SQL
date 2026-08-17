package onetoone.BoenSystemTest;

import onetoone.Services.Lobby.Lobby;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LobbyTests {

    private Lobby lobby;
    private Person mockHost;
    private Person mockPlayer1;
    private PersonRepository mockPersonRepo;

    @Before
    public void setup() {
        mockHost = mock(Person.class);
        when(mockHost.getId()).thenReturn(1);
        when(mockHost.getUsername()).thenReturn("HostUser");

        mockPlayer1 = mock(Person.class);
        when(mockPlayer1.getId()).thenReturn(2);
        when(mockPlayer1.getUsername()).thenReturn("Player1");

        mockPersonRepo = mock(PersonRepository.class);
        when(mockPersonRepo.findById(1)).thenReturn(mockHost);
        when(mockPersonRepo.findById(2)).thenReturn(mockPlayer1);

        lobby = new Lobby(mockHost, "ABC123");
    }

    @Test
    public void testInitialLobbyState() {
        assertEquals("ABC123", lobby.getCode());
        assertEquals("HostUser's Lobby", lobby.getName());
        assertEquals(1, lobby.getHostId());
        assertTrue(lobby.getPlayerIds().contains(1));
        assertFalse(lobby.isGameStarted());
        assertTrue(lobby.isActive());
        assertEquals(4, lobby.getMaxPlayers());
    }

    @Test
    public void testAddPlayer() {
        assertTrue(lobby.addPlayer(mockPlayer1));
        assertTrue(lobby.getPlayerIds().contains(2));

        assertFalse(lobby.addPlayer(mockPlayer1));

        Person extra1 = mock(Person.class); when(extra1.getId()).thenReturn(3);
        Person extra2 = mock(Person.class); when(extra2.getId()).thenReturn(4);
        Person extra3 = mock(Person.class); when(extra3.getId()).thenReturn(5);

        assertTrue(lobby.addPlayer(extra1));
        assertTrue(lobby.addPlayer(extra2));
        assertFalse(lobby.addPlayer(extra3));
    }

    @Test
    public void testRemovePlayer() {
        lobby.addPlayer(mockPlayer1);
        lobby.toggleReady(2);
        lobby.removePlayer(mockPlayer1);
        assertFalse(lobby.getPlayerIds().contains(2));
        assertFalse(lobby.getReadyPlayerIds().contains(2));
    }

    @Test
    public void testToggleReady() {
        lobby.addPlayer(mockPlayer1);
        lobby.toggleReady(2);
        assertTrue(lobby.getReadyPlayerIds().contains(2));
        lobby.toggleReady(2);
        assertFalse(lobby.getReadyPlayerIds().contains(2));

        lobby.toggleReady(999);
        assertFalse(lobby.getReadyPlayerIds().contains(999));
    }

    @Test
    public void testUnready() {
        lobby.addPlayer(mockPlayer1);
        lobby.toggleReady(2);
        lobby.unready(2);
        assertFalse(lobby.getReadyPlayerIds().contains(2));
    }

    @Test
    public void testIsHost() {
        assertTrue(lobby.isHost(mockHost));
        assertFalse(lobby.isHost(mockPlayer1));
    }

    @Test
    public void testAllReady() {
        lobby.addPlayer(mockPlayer1);
        lobby.setMaxPlayers(2);
        assertFalse(lobby.allReady());
        lobby.toggleReady(1);
        lobby.toggleReady(2);
        assertTrue(lobby.allReady());
    }

    @Test
    public void testGetReadyStatus() {
        lobby.addPlayer(mockPlayer1);
        lobby.toggleReady(2);
        List<Map<String, Object>> status = lobby.getReadyStatus(mockPersonRepo);
        assertEquals(2, status.size());
        for (Map<String, Object> pStatus : status) {
            int id = (int) pStatus.get("id");
            if (id == 2) assertTrue((boolean) pStatus.get("ready"));
            else assertFalse((boolean) pStatus.get("ready"));
        }
    }

    @Test
    public void testGetPlayers() {
        lobby.addPlayer(mockPlayer1);
        List<Person> players = lobby.getPlayers(mockPersonRepo);
        assertEquals(2, players.size());
    }

    @Test
    public void testGetHost() {
        Person host = lobby.getHost(mockPersonRepo);
        assertEquals(mockHost, host);
    }
}




