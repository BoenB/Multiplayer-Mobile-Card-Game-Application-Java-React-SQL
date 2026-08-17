package onetoone.Controllers;

import onetoone.Services.Cards.Cards;
import onetoone.Services.Cards.CardsRepository;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Cards.PersonCardRepository;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 * @author Vivek Bengre
 * @author William Frommelt
 * 
 */ 

@RestController
public class PersonCardController {

    @Autowired
    public PersonRepository PersonRepository;

    @Autowired
    public PersonCardRepository PersonCardRepository;

    @Autowired
    public CardsRepository cardsRepository;

    static class Card {
        private int cardId;

        public int getCardId() {
            return cardId;
        }

        public void setCardId(int cardId) {
            this.cardId = cardId;
        }
    }

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    // Get all unlockedcards for user
    @GetMapping(path = "/PersonCards/{id}")
    public List<Map<String, Object>> getPersonCards(@PathVariable int id) {
        Person person = PersonRepository.findById(id); // custom method
        if (person == null) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> result = new ArrayList<>();

        for (PersonCard pc : person.getPersonCards()) {
            Map<String, Object> cardInfo = new LinkedHashMap<>();

            cardInfo.put("id", pc.getId());
            cardInfo.put("inBattleDeck", pc.isInBattleDeck());
            cardInfo.put("card_Id", pc.getCard_Id());
            Cards card = cardsRepository.findById(pc.getCard_Id()).orElse(null);
            cardInfo.put("cardName", card != null ? card.getName() : "Unknown");
            cardInfo.put("personId", pc.getPersonId());
            Person cardOwner = PersonRepository.findById(pc.getPersonId());
            cardInfo.put("username", cardOwner != null ? cardOwner.getUsername() : "Unknown");
            result.add(cardInfo);
        }

        return result;
    }

    // Unlock card for user
    @PostMapping(path = "/PersonCards/{personId}/Add")
    String createPersonCard(@PathVariable int personId, @RequestBody Card card) {

        Person person = PersonRepository.findById(personId);
        Cards cardAdded = cardsRepository.findByCardId(card.cardId);
        PersonCard personCard1 = new PersonCard(cardAdded, person);
        person.getPersonCards().add(personCard1);
        PersonCardRepository.save(personCard1);
        return success;
    }

    // Lock card for user
    @DeleteMapping(path = "/PersonCards/{personId}/{cardId}/remove")
    String removePersonCard(@PathVariable int personId, @PathVariable int cardId) {

        Person person = PersonRepository.findById(personId);
        if (person == null) {
            return "{message: Failed, Person doesn't exist}";
        }
        for (PersonCard card : person.getPersonCards()) {
            if (card.getCard_Id() == cardId) {
                person.getPersonCards().remove(card);
                PersonCardRepository.deleteById(cardId);
                return success;
            }
        }
        return failure;
    }

    // Unlock Random Card
    @PostMapping(path = "/PersonCards/{personId}/UnlockRandom")
    public Map<String, Object> unlockRandomCard(@PathVariable int personId) {
        Map<String, Object> response = new HashMap<>();

        Person person = PersonRepository.findById(personId);
        if (person == null) {
            response.put("message", "Failed, Person not found");
            return response;
        }

        List<Cards> allCards = cardsRepository.findAll();
        if (allCards.isEmpty()) {
            response.put("message", "No cards exist in database");
            return response;
        }

        // Get IDs of cards already owned
        Set<Integer> ownedCardIds = person.getPersonCards().stream()
                .map(PersonCard::getCard_Id)
                .collect(Collectors.toSet());

        // Filter cards that are still locked
        List<Cards> lockedCards = allCards.stream()
                .filter(c -> !ownedCardIds.contains(c.getCardId()))
                .toList();

        if (lockedCards.isEmpty()) {
            response.put("message", "All cards already unlocked!");
            return response;
        }

        Cards randomCard = lockedCards.get(new Random().nextInt(lockedCards.size()));
        boolean alreadyUnlocked = person.getPersonCards().stream()
                .anyMatch(pc -> pc.getCard_Id() == randomCard.getCardId());
        if (alreadyUnlocked) {
            response.put("message", "Card already unlocked! Try again.");
            return response;
        }
        PersonCard newPersonCard = new PersonCard(randomCard, person);
        PersonCardRepository.save(newPersonCard);
        response.put("message", "Card unlocked successfully!");
        response.put("card", randomCard);
        return response;
    }

    // Unlock all cards for a person
    @PostMapping("/PersonCards/{personId}/UnlockAll")
    public Map<String, Object> unlockAllCards(@PathVariable int personId) {
        Map<String, Object> response = new HashMap<>();

        Person person = PersonRepository.findById(personId);
        if (person == null) {
            response.put("message", "Failed — person not found");
            return response;
        }

        List<Cards> allCards = cardsRepository.findAll();
        if (allCards.isEmpty()) {
            response.put("message", "No cards exist in the database");
            return response;
        }

        // Add any missing cards
        List<PersonCard> newCards = new ArrayList<>();
        for (Cards c : allCards) {
            boolean alreadyHas = person.getPersonCards().stream()
                    .anyMatch(pc -> pc.getCard_Id() == c.getCardId());
            if (!alreadyHas) {
                newCards.add(new PersonCard(c, person));
            }
        }

        if (newCards.isEmpty()) {
            response.put("message", "All cards already unlocked");
            return response;
        }

        person.getPersonCards().addAll(newCards);
        PersonCardRepository.saveAll(newCards);
        response.put("message", "All cards unlocked successfully!");
        response.put("count", newCards.size());
        return response;
    }

    // Lock all cards for user
    @DeleteMapping("/PersonCards/{personId}/LockAll")
    public Map<String, Object> lockAllCards(@PathVariable int personId) {
        Map<String, Object> response = new HashMap<>();

        Person person = PersonRepository.findById(personId);
        if (person == null) {
            response.put("message", "Failed — person not found");
            return response;
        }

        List<PersonCard> ownedCards = new ArrayList<>(person.getPersonCards());
        if (ownedCards.isEmpty()) {
            response.put("message", "No cards to remove");
            return response;
        }

        PersonCardRepository.deleteAll(ownedCards);
        person.getPersonCards().clear();
        PersonRepository.save(person);

        response.put("message", "All cards locked");
        response.put("count", ownedCards.size());
        return response;
    }
}