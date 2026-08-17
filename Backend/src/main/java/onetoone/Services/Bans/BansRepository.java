package onetoone.Services.Bans;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for accessing and managing Card data.
 */
public interface BansRepository extends JpaRepository<Bans, Integer> {

    Bans findById(int banId);

    Bans findByBanUsername(String banUsername);

}