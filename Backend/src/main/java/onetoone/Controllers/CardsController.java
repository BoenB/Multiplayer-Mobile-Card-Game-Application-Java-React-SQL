package onetoone.Controllers;

import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Cards.PersonCardRepository;
import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.Cards.CardsRepository;
import onetoone.Services.Cards.Cards;
import onetoone.Services.Store.Store;
import onetoone.Services.Store.StoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class CardsController {

    @Autowired
    public CardsRepository cardsRepository;

    @Autowired
    public PersonRepository personRepository;

    @Autowired
    public StoreRepository storeRepository;

    @Autowired
    public PersonCardRepository personCardRepository;


    // Create Card
    @PostMapping("/Cards")
    public Map<String, String> createCard(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        Integer attack = (Integer) body.get("attack");
        Integer defense = (Integer) body.get("defense");
        Integer health = (Integer) body.get("health");
        String pictureUrl = (String) body.get("pictureUrl");
        String battlePictureUrl = (String) body.get("battlePictureUrl");

        Map<String, String> response = new HashMap<>();

        if (name == null || attack == null || defense == null || health == null) {
            response.put("message", "Missing one or more required fields");
            return response;
        }

        Cards newCard = new Cards(name, attack, defense, health, pictureUrl, battlePictureUrl);
        cardsRepository.save(newCard);

        response.put("message", "Card created successfully");
        return response;
    }

    // Get All Cards
    @GetMapping("/Cards")
    public List<Cards> getAllCards() {
        return cardsRepository.findAll();
    }

    // Get Card by ID (no Optional)
    @GetMapping("/Cards/{cardId}")
    public ResponseEntity<?> getCardById(@PathVariable int cardId) {
        Cards card = cardsRepository.findById(cardId).orElse(null);
        if (card == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Card not found"));
        }
        return ResponseEntity.ok(card);
    }

    // Update Card
    @PutMapping("/Cards/{cardId}")
    public ResponseEntity<Map<String, String>> updateCard(@PathVariable int cardId, @RequestBody Map<String, Object> body) {
        Cards card = cardsRepository.findById(cardId).orElse(null);
        Map<String, String> response = new HashMap<>();

        if (card == null) {
            response.put("message", "Card not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        if (body.containsKey("name")) card.setName((String) body.get("name"));
        if (body.containsKey("attack")) card.setAttack((Integer) body.get("attack"));
        if (body.containsKey("defense")) card.setDefense((Integer) body.get("defense"));
        if (body.containsKey("health")) card.setHealth((Integer) body.get("health"));
        if (body.containsKey("pictureUrl")) card.setPictureUrl((String) body.get("pictureUrl"));
        if (body.containsKey("battlePictureUrl")) card.setBattlePictureUrl((String) body.get("battlePictureUrl"));

        cardsRepository.save(card);
        response.put("message", "Card updated successfully");
        return ResponseEntity.ok(response);
    }

    // Delete Card
    @DeleteMapping("/Cards/{cardId}")
    public ResponseEntity<Map<String, String>> deleteCard(@PathVariable int cardId) {
        Map<String, String> response = new HashMap<>();

        if (!cardsRepository.existsById(cardId)) {
            response.put("message", "Card not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Store storeEntry = storeRepository.findByCard_CardId(cardId);
        if (storeEntry != null) {
            storeRepository.delete(storeEntry);
        }
        List<PersonCard> allLinks = personCardRepository.findAll();
        for (PersonCard pc : allLinks) {
            if (pc.getCard_Id() == cardId) {
                personCardRepository.delete(pc);
            }
        }
        cardsRepository.deleteById(cardId);
        response.put("message", "Card deleted successfully everywhere");
        return ResponseEntity.ok(response);
    }

    // Clean Database of Cards
    @DeleteMapping("/Cards/Cleanup")
    public ResponseEntity<Map<String, String>> cleanupCards() {
        Map<String, String> response = new HashMap<>();

        int removedPersonLinks = 0;
        int removedStoreLinks = 0;

        // Clean PersonCard
        List<PersonCard> allLinks = personCardRepository.findAll();
        for (PersonCard pc : allLinks) {
            if (!cardsRepository.existsById(pc.getCard_Id())) {
                personCardRepository.delete(pc);
                removedPersonLinks++;
            }
        }

        // Clean Store
        List<Store> storeItems = storeRepository.findAll();
        for (Store st : storeItems) {
            if (!cardsRepository.existsById(st.getCard().getCardId())) {
                storeRepository.delete(st);
                removedStoreLinks++;
            }
        }
        int orphanRemoved = 0;
        List<Cards> allCards = cardsRepository.findAll();
        for (Cards c : allCards) {
            boolean hasOwner = allLinks.stream().anyMatch(pc -> pc.getCard_Id() == c.getCardId());
            boolean inStore = storeRepository.findByCard_CardId(c.getCardId()) != null;

            if (!hasOwner && !inStore) {
                cardsRepository.delete(c);
                orphanRemoved++;
            }
        }
        response.put("orphanCardsRemoved", String.valueOf(orphanRemoved));
        response.put("personCardLinksRemoved", String.valueOf(removedPersonLinks));
        response.put("storeLinksRemoved", String.valueOf(removedStoreLinks));
        response.put("message", "Cleanup complete");
        return ResponseEntity.ok(response);
    }

    // Get pictureUrl
    @GetMapping("/Cards/{cardId}/picture")
    public ResponseEntity<Map<String, String>> getCardPictureUrl(@PathVariable int cardId) {
        Cards card = cardsRepository.findById(cardId).orElse(null);
        if (card == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Card not found"));
        }
        return ResponseEntity.ok(Map.of("pictureUrl", card.getPictureUrl()));
    }

    // Get battlePictureUrl
    @GetMapping("/Cards/{cardId}/battlePicture")
    public ResponseEntity<Map<String, String>> getCardBattlePictureUrl(@PathVariable int cardId) {
        Cards card = cardsRepository.findById(cardId).orElse(null);
        if (card == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Card not found"));
        }
        return ResponseEntity.ok(Map.of("battlePictureUrl", card.getBattlePictureUrl()));
    }
}