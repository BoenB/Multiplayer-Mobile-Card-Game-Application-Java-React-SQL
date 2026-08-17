package onetoone.Controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.transaction.Transactional;
import onetoone.Services.Cards.Cards;
import onetoone.Services.Cards.CardsRepository;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Cards.PersonCardRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.Persons.Person;

/**
 * 
 * @author Vivek Bengre
 * @author William Frommelt
 * 
 */ 

@RestController
public class PersonController {

    @Autowired
    public PersonRepository PersonRepository;

    @Autowired
    public PersonCardRepository PersonCardRepository;

    @Autowired
    public PersonStatRepository PersonStatRepository;

    @Autowired
    public CardsRepository cardsRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    private String battleDeckFull = "{\"message\":\"Battle deck has 10 cards!!(FULL)\"}";

    @GetMapping(path = "/Persons")
    List<Person> getAllPersons(){
        return PersonRepository.findAll();
    }

    @GetMapping(path = "/Persons/{id}")
    Person getPersonById(@PathVariable int id){
        return PersonRepository.findById(id);
    }

    @PostMapping(path = "/Persons/Signup")
    String createPerson(@RequestBody Person Person){
        if (Person == null) {
            return failure;
        }
        if (Person.getUsername() == null || Person.getUsername().isBlank()) {
            return "{message: Failed, invalid username (empty)}";
        }
        if (Person.getEmailId() == null || Person.getEmailId().isBlank()) {
            return "{message: Failed, invalid email (empty)}";
        }
        if (Person.getPassword() == null || Person.getPassword().isBlank()) {
            return "{message: Failed, invalid password (empty)}";
        }
        if (PersonRepository.findByUsername(Person.getUsername()) != null) {
            return "{message: Failed, username already taken}";
        }
        if (PersonRepository.findByEmailId(Person.getEmailId()) != null) {
            return "{message: Failed, email already registered}";
        }

        Person.setPassword(passwordEncoder.encode(Person.getPassword()));
        PersonRepository.save(Person);
        PersonStat personStat = new PersonStat(Person);
        PersonStatRepository.save(personStat);
        return success;
    }

    @DeleteMapping(path = "/Persons/{id}/delete")
    String deletePerson(@PathVariable int id){
        Person person = PersonRepository.findById(id);
        if (person == null) {
           return "{message: Failed, Person doesn't exist}";
        }
        PersonRepository.deleteById(id);
        return success;
    }

    @GetMapping(path = "/BattleDeck/{id}")
    List<PersonCard> getBattleDeckById(@PathVariable int id){
        Person person = PersonRepository.findById(id);
        return person.getBattleDeck();
    }

    @PostMapping(path = "/BattleDeck/{personId}/{personCardId}/Add")
    String AddToBattleDeck(@PathVariable int personId, @PathVariable int personCardId) {
        Person person = PersonRepository.findById(personId);
        Map<String, Object> response = new HashMap<>();

        if (person == null) {
            return "{message: Failed, Person doesn't exist}";
        }
        if (person.getBattleDeck().size() <= 10) {
            for (PersonCard personCard : person.getPersonCards()) {
                if (personCard.getCard_Id() == personCardId) {
                    personCard.setInBattleDeck(true);
                    PersonCardRepository.save(personCard);
                    return success;
                }
            }
            return "{message: Failed, Card not found in Person's cards}";
        }
        else if (person.getBattleDeck().size() > 10) {
            return battleDeckFull;
        }
        return failure;
    }

    @DeleteMapping(path = "/BattleDeck/{personId}/{cardId}/remove")
    String removeFromBattleDeck(@PathVariable int personId, @PathVariable int cardId) {

        Person person = PersonRepository.findById(personId);
        if (person == null) {
            return "{message: Failed, Person doesn't exist}";
        }

        List<PersonCard> battleDeck = person.getBattleDeck();
        if (battleDeck == null || battleDeck.isEmpty()) {
            return "{message: Failed, BattleDeck is empty or null}";
        }

        for (PersonCard personCard : battleDeck) {
            if (personCard != null && personCard.getCard_Id() == cardId) {
                personCard.setInBattleDeck(false);
                PersonCardRepository.save(personCard);
                return success;
            }
        }
        return "{message: Failed, Card not found in BattleDeck";
    }

    // Login controller
    @PostMapping("/Persons/login")
    public String login(@RequestBody Person loginRequest) {
        if (loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
            return "message: Username or password missing";
        }

        // Look for person by username and pasword
        List<Person> persons = PersonRepository.findAll();
        for (Person person : persons) {
            if (person.getUsername().equals(loginRequest.getUsername())
                    && passwordEncoder.matches(loginRequest.getPassword(), person.getPassword())) {
                return "{message: Login successful}";
            }
        }

        return "message: Invalid username or password";
    }

    // Change username
    @PutMapping("/Persons/changeUsername")
    public String changeUsername(@RequestBody Map<String, String> body) {
        String oldUsername = body.get("oldUsername");
        String newUsername = body.get("newUsername");
        String password = body.get("password");

        if (oldUsername == null || newUsername == null || password == null) {
            return "message: Username or password missing";
        }

        List<Person> persons = PersonRepository.findAll();
        for (Person person : persons) {
            if (person.getUsername().equals(newUsername)) {
                return "message: Username already taken";
            }
        }

        for (Person person : persons) {
            if (person.getUsername().equals(oldUsername) && passwordEncoder.matches(password, person.getPassword())) {
                person.setUsername(newUsername);
                PersonRepository.save(person);
                return "message: Username updated successfully";
            }
        }

        return "message: Invalid username or password";
    }

    @PutMapping("/Persons/changePassword")
    public String changePassword(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        if (username == null || oldPassword == null || newPassword == null) {
            return "message: Missing username or password";
        }

        List<Person> persons = PersonRepository.findAll();
        for (Person person : persons) {
            if (person.getUsername().equals(username) && passwordEncoder.matches(oldPassword, person.getPassword())) {
                person.setPassword(passwordEncoder.encode(newPassword));
                PersonRepository.save(person);
                return "message: Password updated successfully";
            }
        }

        return "message: Invalid username or password";
    }


    @PostMapping("/Persons/{personId}/{friendId}/friend")
    String addFriend(@PathVariable int personId, @PathVariable int friendId) {

        if (personId == friendId) {
            return "message: Failed, cannot friend yourself";
        }

        Person person = PersonRepository.findById(personId);
        if (person == null) {
            return "message: Failed, Person or friend doesn't exist";
        }

        Person friend = PersonRepository.findById(friendId);
        if (friend == null) {
            return "message: Failed, Person or friend doesn't exist";
        }

        if (person.getFriendsList().contains(friendId)) {
            return "message: Already friends";
        }

        person.addFriend(friendId);
        PersonRepository.save(person);
        return "message: Success";
    }

    @DeleteMapping("/Persons/{personId}/{friendId}/unfriend")
    @Transactional
    public String removeFriend(@PathVariable int personId, @PathVariable int friendId) {
        if (personId == friendId) {
            return "message: Failed, cannot un-friend yourself";
        }

        Person person = PersonRepository.findById(personId);
        Person friend = PersonRepository.findById(friendId);

        if (person == null || friend == null){
            return "message: Failed, Person or friend doesn't exist";
        }

        boolean removed = person.getFriendsList().remove(friendId);
        if (!removed) {
            return "message: Not friends";
        }

        return success;
    }

    @GetMapping("/Persons/{personId}/friends")
    ArrayList<Integer> getPersonsFriends(@PathVariable int personId) {

        ArrayList<Integer> friendsList = new ArrayList<>();
        Person person = PersonRepository.findById(personId);

        for (Integer p : person.getFriendsList()) {
            friendsList.add(p);
        }

        return friendsList;
    }

    // Get personId from username
    @GetMapping("/Persons/getId/{username}")
    public Map<String, Object> getPersonIdByUsername(@PathVariable String username) {
        Person person = PersonRepository.findByUsername(username);
        Map<String, Object> response = new HashMap<>();

        if (person != null) {
            response.put("message", "success");
            response.put("personId", person.getId());
        } else {
            response.put("message", "failure");
            response.put("error", "User not found");
        }

        return response;
    }

    // Switch card in battledeck with a new one for the person
    @PostMapping("/BattleDeck/{personId}/switch/{oldCardId}/{newCardId}")
    public Map<String, Object> switchBattleDeckCard(
            @PathVariable int personId,
            @PathVariable int oldCardId,
            @PathVariable int newCardId) {

        Map<String, Object> response = new HashMap<>();
        Person person = PersonRepository.findById(personId);
        if (person == null) {
            response.put("message", "failure");
            response.put("error", "Person not found");
            return response;
        }

        // Find old and new cards
        PersonCard oldCard = null;
        PersonCard newCard = null;

        for (PersonCard card : person.getPersonCards()) {
            if (card.getCard_Id() == oldCardId) {
                oldCard = card;
            } else if (card.getCard_Id() == newCardId) {
                newCard = card;
            }
        }

        if (oldCard == null) {
            response.put("message", "failure");
            response.put("error", "Old card not found in person's cards");
            return response;
        }

        if (newCard == null) {
            response.put("message", "failure");
            response.put("error", "New card not found in person's cards");
            return response;
        }

        if (!oldCard.isInBattleDeck()) {
            response.put("message", "failure");
            response.put("error", "Old card is not in the battle deck");
            return response;
        }

        if (newCard.isInBattleDeck()) {
            response.put("message", "failure");
            response.put("error", "New card is already in the battle deck");
            return response;
        }

        // swap
        oldCard.setInBattleDeck(false);
        newCard.setInBattleDeck(true);
        PersonCardRepository.save(oldCard);
        PersonCardRepository.save(newCard);

        // Get card names
        Optional<Cards> oldCardOpt = cardsRepository.findById(oldCardId);
        String oldCardName = oldCardOpt.map(Cards::getName).orElse("Unknown Card");
        Optional<Cards> newCardOpt = cardsRepository.findById(newCardId);
        String newCardName = newCardOpt.map(Cards::getName).orElse("Unknown Card");
        response.put("message", "success");
        response.put("swappedOutId", oldCardId);
        response.put("swappedOutName", oldCardName);
        response.put("swappedInId", newCardId);
        response.put("swappedInName", newCardName);
        return response;
    }

    // Add a certain amount of currency to the player's account
    @PostMapping("/Persons/{personId}/addBalance")
    public Map<String, Object> addCurrency(@PathVariable int personId, @RequestBody Map<String, Integer> body) {
        Map<String, Object> response = new HashMap<>();
        Person person = PersonRepository.findById(personId);
        if (person == null) {
            response.put("message", "failure");
            response.put("error", "Person not found");
            return response;
        }
        int amount = body.getOrDefault("amount", 0);
        int oldBalance = person.getCurrency();
        person.setCurrency(oldBalance + amount);
        PersonRepository.save(person);
        response.put("message", "success");
        response.put("oldBalance", oldBalance);
        response.put("newBalance", person.getCurrency());
        return response;
    }

    // Subtract currency from a person
    @PostMapping("/Persons/{personId}/subBalance")
    public Map<String, Object> takeCurrency(@PathVariable int personId, @RequestBody Map<String, Integer> body) {
        Map<String, Object> response = new HashMap<>();
        Person person = PersonRepository.findById(personId);
        if (person == null) {
            response.put("message", "failure");
            response.put("error", "Person not found");
            return response;
        }
        int amount = body.getOrDefault("amount", 0);
        int oldBalance = person.getCurrency();
        if (oldBalance < amount) {
            response.put("message", "failure");
            response.put("error", "Not enough balance");
            response.put("oldBalance", oldBalance);
            response.put("attemptedDeduction", amount);
            return response;
        }
        person.setCurrency(oldBalance - amount);
        PersonRepository.save(person);
        response.put("message", "success");
        response.put("oldBalance", oldBalance);
        response.put("newBalance", person.getCurrency());
        return response;
    }

    // Get person's current currency
    @GetMapping("/Persons/{personId}/balance")
    public Map<String, Object> getPersonCurrency(@PathVariable int personId) {
        Map<String, Object> response = new HashMap<>();
        Person person = PersonRepository.findById(personId);
        if (person == null) {
            response.put("message", "failure");
            response.put("error", "Person not found");
            return response;
        }
        response.put("message", "success");
        response.put("currency", person.getCurrency());
        return response;
    }
}
