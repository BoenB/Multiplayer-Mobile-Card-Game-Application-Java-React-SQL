package onetoone.Services.Person_Stats;


import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 
 * @author William Frommelt
 * 
 */ 

public interface PersonStatRepository extends JpaRepository<PersonStat, Integer> {

    PersonStat findById(int id);

    PersonStat findByPerson_Id(int id);

    void deleteById(int id);


}
