package onetoone.Services.Chat;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByLobbyCodeOrderBySentAsc(String lobbyCode);
}
