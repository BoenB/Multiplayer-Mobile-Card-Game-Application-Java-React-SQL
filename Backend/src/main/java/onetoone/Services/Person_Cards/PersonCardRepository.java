package onetoone.Services.Person_Cards;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 
 * @author William Frommelt
 * 
 */ 

public interface PersonCardRepository extends JpaRepository<PersonCard, Integer> {
    
    PersonCard findById(int id);

    void deleteById(int id);

}
