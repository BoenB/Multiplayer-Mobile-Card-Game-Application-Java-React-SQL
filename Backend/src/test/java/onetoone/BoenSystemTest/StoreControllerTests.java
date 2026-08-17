package onetoone.BoenSystemTest;

import onetoone.Controllers.StoreController;
import onetoone.Services.Cards.Cards;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Cards.PersonCardRepository;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import onetoone.Services.Store.Store;
import onetoone.Services.Store.StoreRepository;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StoreControllerTests {

    private StoreController storeController;
    private StoreRepository storeRepo;
    private PersonRepository personRepo;
    private PersonCardRepository personCardRepo;

    private Person mockPerson1;
    private Person mockPerson2;
    private Cards mockCard1;
    private Cards mockCard2;
    private Store mockStore1;
    private Store mockStore2;
    private PersonCard mockPersonCard;

    @Before
    public void setUp() {
        // Mock repositories
        storeRepo = mock(StoreRepository.class);
        personRepo = mock(PersonRepository.class);
        personCardRepo = mock(PersonCardRepository.class);

        storeController = new StoreController();
        storeController.storeRepository = storeRepo;
        storeController.personRepository = personRepo;
        storeController.personCardRepository = personCardRepo;

        // Mock cards
        mockCard1 = mock(Cards.class);
        when(mockCard1.getCardId()).thenReturn(1);
        when(mockCard1.getName()).thenReturn("Fire Dragon");
        when(mockCard1.getAttack()).thenReturn(5);
        when(mockCard1.getDefense()).thenReturn(5);
        when(mockCard1.getHealth()).thenReturn(5);
        when(mockCard1.getPictureUrl()).thenReturn("firePic");

        mockCard2 = mock(Cards.class);
        when(mockCard2.getCardId()).thenReturn(2);
        when(mockCard2.getName()).thenReturn("Water Knight");
        when(mockCard2.getAttack()).thenReturn(3);
        when(mockCard2.getDefense()).thenReturn(4);
        when(mockCard2.getHealth()).thenReturn(5);
        when(mockCard2.getPictureUrl()).thenReturn("waterPic");

        // Mock store items
        mockStore1 = mock(Store.class);
        when(mockStore1.getCard()).thenReturn(mockCard1);
        when(mockStore1.getPrice()).thenReturn(100);

        mockStore2 = mock(Store.class);
        when(mockStore2.getCard()).thenReturn(mockCard2);
        when(mockStore2.getPrice()).thenReturn(150);

        // Mock persons
        mockPerson1 = mock(Person.class);
        when(mockPerson1.getId()).thenReturn(1);
        when(mockPerson1.getCurrency()).thenReturn(500);
        mockPersonCard = mock(PersonCard.class);
        when(mockPersonCard.getCard_Id()).thenReturn(2); // person1 owns card 2
        //when(mockPerson1.getPersonCards()).thenReturn(new HashSet<>(List.of(mockPersonCard)));

        mockPerson2 = mock(Person.class);
        when(mockPerson2.getId()).thenReturn(2);
        when(mockPerson2.getCurrency()).thenReturn(50);
        //when(mockPerson2.getPersonCards()).thenReturn(new HashSet<>());

        // Repository behavior
        when(storeRepo.findAll()).thenReturn(List.of(mockStore1, mockStore2));
        when(storeRepo.findByCard_CardId(1)).thenReturn(mockStore1);
        when(storeRepo.findByCard_CardId(2)).thenReturn(mockStore2);

        when(personRepo.findById(1)).thenReturn(mockPerson1);
        when(personRepo.findById(2)).thenReturn(mockPerson2);
    }


    @Test
    public void buyCard() {
        Map<String, Object> response = storeController.buyCard(2, 1);
        assertEquals("failure", response.get("message"));
        assertEquals(null, response.get("cardId"));
    }

    @Test
    public void canAfford() {
        Map<String, Object> response = storeController.canAfford(1, 1);
        assertEquals("success", response.get("message"));
        assertTrue((Boolean) response.get("canAfford"));
    }

    @Test
    public void getAllStoreItemsTest() {
        List<Map<String, Object>> items = storeController.getAllStoreItems();
        assertEquals(2, items.size());
    }

    @Test
    public void getCardInfoTest() {
        Map<String, Object> info = storeController.getCardInfo(1);
        assertEquals("success", info.get("message"));
        assertEquals(1, info.get("cardId"));
    }

    @Test
    public void updateCardPriceTest() {
        Map<String, Integer> body = Map.of("price", 200);
        Map<String, Object> result = storeController.updateCardPrice(1, body);
        assertEquals("Price updated successfully", result.get("message"));
        assertEquals(200, result.get("newPrice"));
    }
}


