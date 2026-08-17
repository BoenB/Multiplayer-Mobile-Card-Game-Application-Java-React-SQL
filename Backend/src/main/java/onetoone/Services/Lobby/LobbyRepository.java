package onetoone.Services.Lobby;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LobbyRepository extends JpaRepository<Lobby, Integer> {
    Lobby findByCode(String code);
}
