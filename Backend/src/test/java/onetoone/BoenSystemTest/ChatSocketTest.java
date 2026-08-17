package onetoone.BoenSystemTest;

import jakarta.websocket.*;
import onetoone.Services.Chat.ChatSocket;
import onetoone.Services.Chat.Message;
import onetoone.Services.Chat.MessageRepository;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.io.IOException;
import java.util.*;

import onetoone.Services.Lobby.Lobby;
import onetoone.Services.Lobby.LobbyRepository;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;

import static org.mockito.Mockito.*;

class ChatSocketTest {

    private ChatSocket socket;
    private MessageRepository msgRepo;
    private LobbyRepository lobbyRepo;
    private PersonRepository personRepo;

    @BeforeEach
    void setup() {
        socket = new ChatSocket();
        msgRepo = mock(MessageRepository.class);
        lobbyRepo = mock(LobbyRepository.class);
        personRepo = mock(PersonRepository.class);
        socket.setMessageRepository(msgRepo);
        socket.setLobbyRepository(lobbyRepo);
        socket.setPersonRepository(personRepo);

        ChatSocket.disconnectUser("ANY");
    }

    private Session mockSession() throws IOException {
        Session s = mock(Session.class);
        RemoteEndpoint.Basic basic = mock(RemoteEndpoint.Basic.class);
        when(s.getBasicRemote()).thenReturn(basic);
        return s;
    }

    @Test
    void testOnOpen_UserAllowed() throws Exception {
        Session session = mockSession();
        Lobby lobby = new Lobby();
        lobby.setActive(true);
        lobby.getPlayerIds().add(1);
        when(lobbyRepo.findByCode("ABC")).thenReturn(lobby);
        Person p = new Person();
        p.setId(1);
        p.setUsername("John");
        when(personRepo.findByUsername("John")).thenReturn(p);

        when(msgRepo.findByLobbyCodeOrderBySentAsc("ABC"))
                .thenReturn(List.of());

        socket.onOpen(session, "John", "ABC");
        verify(session.getBasicRemote(), atLeastOnce()).sendText(anyString());
    }

    @Test
    void testOnOpen_UserNotInLobby() throws Exception {
        Session session = mockSession();
        Lobby lobby = new Lobby();
        lobby.setActive(true);
        lobby.getPlayerIds().add(99);
        when(lobbyRepo.findByCode("ABC")).thenReturn(lobby);
        Person p = new Person();
        p.setId(1);
        when(personRepo.findByUsername("John")).thenReturn(p);
        socket.onOpen(session, "John", "ABC");
        verify(session).close(any());
    }

    @Test
    void testOnMessage() throws Exception {
        Session session = mockSession();
        ChatSocket.lobbySessions.put("ABC", new HashMap<>(Map.of(session, "John")));
        socket.onMessage(session, "ABC", "Hello!");
        verify(msgRepo).save(any());
        verify(session.getBasicRemote()).sendText(contains("Hello!"));
    }

    @Test
    void testOnClose() throws Exception {
        Session session = mockSession();
        ChatSocket.lobbySessions.put("ABC", new HashMap<>(Map.of(session, "John")));

        socket.onClose(session, "ABC");

        verify(session.getBasicRemote(), never()).sendText(any());
    }

    @Test
    void testFormatMessages() {
        String sysMsg = socket.formatSystemMessage("OK");
        Assertions.assertEquals("[SYSTEM] OK", sysMsg);

        String userMsg = socket.formatUserMessage("Bob", "Hi");
        Assertions.assertTrue(userMsg.contains("Bob"));
        Assertions.assertTrue(userMsg.contains("Hi"));
    }

    @Test
    void testDisconnectUser() throws Exception {
        Session session = mockSession();
        ChatSocket.lobbySessions.put("XYZ", new HashMap<>(Map.of(session, "John")));
        ChatSocket.disconnectUser("John");
        verify(session).close();
        Assertions.assertTrue(ChatSocket.lobbySessions.get("XYZ").isEmpty());
    }

    @Test
    void testMessageEntity() {
        Message m = new Message("A", "L1", "Hi");
        m.setId(10L);
        m.setSent(new Date());

        Assertions.assertEquals("A", m.getUserName());
        Assertions.assertEquals("L1", m.getLobbyCode());
        Assertions.assertEquals("Hi", m.getContent());
        Assertions.assertNotNull(m.getSent());
    }
}



