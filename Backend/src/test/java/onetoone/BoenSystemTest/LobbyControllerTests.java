package onetoone.BoenSystemTest;

import onetoone.Controllers.LobbyController;
import onetoone.Services.Lobby.Lobby;
import onetoone.Services.Lobby.LobbyRepository;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LobbyControllerTests {

    private LobbyController lobbyController;
    private LobbyRepository lobbyRepository;
    private PersonRepository personRepository;

    private Person mockHost;
    private Lobby mockLobby;

    @Before
    public void setUp() {
        lobbyRepository = mock(LobbyRepository.class);
        personRepository = mock(PersonRepository.class);

        lobbyController = new LobbyController();
        lobbyController.lobbyRepository = lobbyRepository;
        lobbyController.personRepository = personRepository;

        mockHost = mock(Person.class);
        when(mockHost.getId()).thenReturn(1);
        when(mockHost.getUsername()).thenReturn("HostUser");

        mockLobby = mock(Lobby.class);
        when(mockLobby.getCode()).thenReturn("ABCDE");
        when(mockLobby.getHost(personRepository)).thenReturn(mockHost);
        when(mockLobby.isActive()).thenReturn(true);
        when(mockLobby.getPlayers(personRepository)).thenReturn(new ArrayList<>(List.of(mockHost)));
        when(mockLobby.getPlayerIds()).thenReturn(new ArrayList<>(List.of(1)));
        when(mockLobby.getMaxPlayers()).thenReturn(4);

        when(personRepository.findById(1)).thenReturn(mockHost);
        when(lobbyRepository.findByCode("ABCDE")).thenReturn(mockLobby);
    }

    @Test
    public void createLobbyTest() {
        Map<String, Object> response = lobbyController.createLobby(1);
        assertEquals("Lobby created", response.get("message"));
        assertEquals("HostUser", response.get("host"));
        verify(lobbyRepository, times(1)).save(any(Lobby.class));
    }

    @Test
    public void joinLobbyTest() {
        Person mockPlayer = mock(Person.class);
        when(mockPlayer.getId()).thenReturn(2);
        when(mockPlayer.getUsername()).thenReturn("Player2");
        when(personRepository.findById(2)).thenReturn(mockPlayer);
        when(mockLobby.getPlayers(personRepository)).thenReturn(new ArrayList<>(List.of(mockHost)));
        when(mockLobby.getPlayerIds()).thenReturn(new ArrayList<>(List.of(1)));
        Map<String, Object> response = lobbyController.joinLobby(2, "ABCDE");
        assertEquals("Joined lobby", response.get("message"));
        assertEquals(1, response.get("playerCount")); // host + new player
        verify(mockLobby, times(1)).addPlayer(mockPlayer);
        verify(lobbyRepository, times(1)).save(mockLobby);
    }

    @Test
    public void leaveLobbyTest() {
        Map<String, Object> response = lobbyController.leaveLobby("ABCDE", 1);
        assertEquals("Player left lobby", response.get("message"));

        verify(mockLobby, times(1)).removePlayer(mockHost);
        verify(lobbyRepository, times(1)).save(mockLobby);
    }

    @Test
    public void toggleReadyTest() {
        Map<String, Object> response = lobbyController.toggleReady("ABCDE", 1);
        assertEquals(true, response.containsKey("readyStatus"));
        verify(lobbyRepository, times(1)).save(mockLobby);
    }

    @Test
    public void unreadyTest() {
        Map<String, Object> response = lobbyController.unready("ABCDE", 1);
        assertEquals("Player marked as not ready", response.get("message"));
        verify(lobbyRepository, times(1)).save(mockLobby);
    }

    @Test
    public void getLobbyTest() {
        Map<String, Object> response = lobbyController.getLobby("ABCDE");
        assertEquals("ABCDE", response.get("lobbyCode"));
        assertEquals("HostUser", response.get("host"));
    }

    @Test
    public void getAllLobbiesTest() {
        when(lobbyRepository.findAll()).thenReturn(new ArrayList<>(List.of(mockLobby)));
        List<Map<String, Object>> response = lobbyController.getAllLobbies();
        assertEquals(1, response.size());
    }

    @Test
    public void deleteLobbyTest() {
        Map<String, Object> response = lobbyController.deleteLobby("ABCDE");
        assertEquals("Lobby deleted successfully", response.get("message"));
        verify(lobbyRepository, times(1)).delete(mockLobby);
    }
}



