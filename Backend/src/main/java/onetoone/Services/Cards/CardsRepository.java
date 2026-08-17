package onetoone.Services.Cards;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for accessing and managing Card data.
 */
public interface CardsRepository extends JpaRepository<Cards, Integer> {

    Cards findByCardId(int cardId);

    Cards findByName(String name);

    void deleteByCardId(int cardId);
}