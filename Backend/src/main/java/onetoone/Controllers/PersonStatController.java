package onetoone.Controllers;

import java.util.List;

import onetoone.Services.Person_Stats.PersonStat;
import onetoone.Services.Person_Stats.PersonStatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.Persons.Person;

/**
 *
 * @author William Frommelt
 *
 */

@RestController
public class PersonStatController {

    @Autowired
    PersonRepository PersonRepository;

    @Autowired
    PersonStatRepository PersonStatRepository;


    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @GetMapping(path = "/PersonStats")
    List<PersonStat> getAllPersonStats(){
        return PersonStatRepository.findAll();
    }

    @GetMapping(path = "/PersonStat/{id}")
    PersonStat getPersonStat(@PathVariable int id){
        return PersonStatRepository.findByPerson_Id(id);
    }

    @PostMapping(path = "/PersonStat/{id}")
    public String createPersonStat(@PathVariable int id) {
        Person person = PersonRepository.findById(id);
        if (person == null){
            return "{message: Failure, Person doesn't exist}";
        }

        PersonStat existing = PersonStatRepository.findByPerson_Id(id);
        if (existing != null) {
            return "{message: Failure, PersonStat already exists}";
        }

        PersonStat personStat = new PersonStat(person);
        PersonStatRepository.save(personStat);
        return success;
    }

    @DeleteMapping(path = "/PersonStat/{id}")
    String deletePersonStat(@PathVariable int id){
        PersonStat personStat = PersonStatRepository.findById(id);
        if (personStat == null) {
            return "{message: Failed, PersonStat doesn't exist}";
        }
        PersonStatRepository.deleteById(id);
        return success;
    }

    @PutMapping(path = "PersonStat/{id}")
    String updatePersonStat(@PathVariable int id, @RequestBody PersonStat newpersonStat){
        PersonStat PersonStat = PersonStatRepository.findByPerson_Id(id);
        if (PersonStat == null) {
            return "{message: Failed, PersonStat doesn't exist}";
        }
        PersonStat.setlevel(newpersonStat.getLevel());
        PersonStat.setGamesPlayed(newpersonStat.getGamesPlayed());
        PersonStat.setGamesWon(newpersonStat.getGamesWon());
        PersonStatRepository.save(PersonStat);
        return success;
    }

}
