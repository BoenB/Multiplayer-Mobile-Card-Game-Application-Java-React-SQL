package onetoone.Controllers;

import onetoone.Services.Cards.Cards;
import onetoone.Services.Cards.CardsRepository;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Cards.PersonCardRepository;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.Store.Store;
import onetoone.Services.Store.StoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@RestController
@RequestMapping("/store")
public class StoreController {

    @Autowired
    public StoreRepository storeRepository;

    @Autowired
    public PersonRepository personRepository;

    @Autowired
    public PersonCardRepository personCardRepository;

    @Autowired
    public CardsRepository cardsRepository;

    // Add every card to the store
    @PostMapping("/SetStore")
    public Map<String, Object> initializeStore() {
        Map<String, Object> response = new HashMap<>();
        List<Cards> allCards = cardsRepository.findAll();
        int defaultPrice = 100; // Set a default price for new store items
        int addedCount = 0;

        for (Cards card : allCards) {
            Store existing = storeRepository.findByCard_CardId(card.getCardId());
            if (existing == null) {
                Store newItem = new Store(card, defaultPrice);
                storeRepository.save(newItem);
                addedCount++;
            }
        }

        response.put("message", "Store initialized");
        response.put("addedItems", addedCount);
        return response;
    }

    // Get all cards in store
    @GetMapping("/all")
    public List<Map<String, Object>> getAllStoreItems() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Store item : storeRepository.findAll()) {
            Cards card = item.getCard();
            Map<String, Object> data = new HashMap<>();
            data.put("cardId", card.getCardId());
            data.put("cardName", card.getName());
            data.put("attack", card.getAttack());
            data.put("defense", card.getDefense());
            data.put("health", card.getHealth());
            data.put("pictureUrl", card.getPictureUrl());
            data.put("price", item.getPrice());
            result.add(data);
        }
        return result;
    }

    // Get a single card's info and price
    @GetMapping("/{cardId}")
    public Map<String, Object> getCardInfo(@PathVariable int cardId) {
        Map<String, Object> response = new HashMap<>();
        Store item = storeRepository.findByCard_CardId(cardId);

        if (item == null) {
            response.put("message", "failure");
            response.put("error", "Card not found in store");
            return response;
        }
        Cards card = item.getCard();
        response.put("cardId", card.getCardId());
        response.put("cardName", card.getName());
        response.put("attack", card.getAttack());
        response.put("defense", card.getDefense());
        response.put("health", card.getHealth());
        response.put("pictureUrl", card.getPictureUrl());
        response.put("price", item.getPrice());
        response.put("message", "success");
        return response;
    }

    // Change the price of a card to the new price.
    @PutMapping("/{cardId}/updatePrice")
    public Map<String, Object> updateCardPrice(@PathVariable int cardId, @RequestBody Map<String, Integer> body) {
        Map<String, Object> response = new HashMap<>();

        Store storeItem = storeRepository.findByCard_CardId(cardId);
        if (storeItem == null) {
            response.put("message", "Card not found in store");
            return response;
        }
        int newPrice = body.getOrDefault("price", storeItem.getPrice());
        storeItem.setPrice(newPrice);
        storeRepository.save(storeItem);
        response.put("message", "Price updated successfully");
        response.put("cardId", cardId);
        response.put("newPrice", newPrice);
        return response;
    }

    // Unlocks the card the person bought with their currency.
    @PostMapping("/{personId}/buy/{cardId}")
    public Map<String, Object> buyCard(@PathVariable int personId, @PathVariable int cardId) {
        Map<String, Object> response = new HashMap<>();
        Person person = personRepository.findById(personId);
        if (person == null) {
            response.put("message", "failure");
            response.put("error", "Person not found");
            return response;
        }
        // Get store item
        Store storeItem = storeRepository.findByCard_CardId(cardId);
        if (storeItem == null) {
            response.put("message", "failure");
            response.put("error", "Card not found in store");
            return response;
        }
        // Check if person already owns the card
        boolean ownsCard = person.getPersonCards().stream()
                .anyMatch(pc -> pc.getCard_Id() == cardId);
        if (ownsCard) {
            response.put("message", "failure");
            response.put("error", "Card already owned");
            return response;
        }
        // Check currency
        int price = storeItem.getPrice();
        if (person.getCurrency() < price) {
            response.put("message", "failure");
            response.put("error", "Not enough currency");
            return response;
        }
        person.setCurrency(person.getCurrency() - price);
        personRepository.save(person);
        Cards card = cardsRepository.findByCardId(cardId);
        PersonCard newCard = new PersonCard(card, person);
        personCardRepository.save(newCard);
        response.put("message", "success");
        response.put("cardId", cardId);
        response.put("newCurrency", person.getCurrency());
        return response;
    }

    // Check if a person can afford a card
    @GetMapping("/{personId}/canAfford/{cardId}")
    public Map<String, Object> canAfford(@PathVariable int personId, @PathVariable int cardId) {
        Map<String, Object> response = new HashMap<>();
        Person person = personRepository.findById(personId);
        if (person == null) {
            response.put("message", "failure");
            response.put("error", "Person not found");
            return response;
        }
        Store storeItem = storeRepository.findByCard_CardId(cardId);
        if (storeItem == null) {
            response.put("message", "failure");
            response.put("error", "Card not found in store");
            return response;
        }
        int price = storeItem.getPrice();
        boolean canAfford = person.getCurrency() >= price;
        response.put("message", "success");
        response.put("personId", personId);
        response.put("cardId", cardId);
        response.put("canAfford", canAfford);
        response.put("currency", person.getCurrency());
        response.put("price", price);
        return response;
    }
}
