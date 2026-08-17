package onetoone;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Cards.PersonCardRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {

        SpringApplication.run(Main.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CommandLineRunner initPerson(PersonRepository personRepository, PersonCardRepository personCardRepository) {
        return args -> {

            //Person person1 = new Person("Boen", "boen@gmail", "hi");

           /*
            Person person1 = new Person("John", "john@somemail.com", "123");
            personRepository.save(person1);
            //personRepository.save(person1);
            //personRepository.save(person1);
            //PersonCard personCard1 = new PersonCard( 1, person1);
            //personCardRepository.save(personCard1);
            //personCardRepository.save(personCard1);
            */
        };
    }
}
