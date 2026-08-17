package onetoone.Services.Persons;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 
 * @author Vivek Bengre
 * @author William Frommelt
 * 
 */ 

public interface PersonRepository extends JpaRepository<Person, Integer> {
    
    Person findById(int id);

    Person findByEmailId(String emailId);

    Person findByUsername(String username);

    void deleteById(int id);

}
