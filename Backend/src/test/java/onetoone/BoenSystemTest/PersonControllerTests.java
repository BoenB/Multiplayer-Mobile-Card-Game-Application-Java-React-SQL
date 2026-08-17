package onetoone.BoenSystemTest;

import onetoone.Controllers.PersonController;
import onetoone.Services.Cards.Cards;
import onetoone.Services.Cards.CardsRepository;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Cards.PersonCardRepository;
import onetoone.Services.Person_Stats.PersonStatRepository;
import onetoone.Services.Persons.Person;
import onetoone.Services.Persons.PersonRepository;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class PersonControllerTests {

    private PersonController personController;
    private PersonRepository personRepository;
    private PersonCardRepository personCardRepository;
    private PersonStatRepository personStatRepository;
    private CardsRepository cardsRepository;

    private Person mockPerson;

    @Before
    public void setUp() {
        personRepository = mock(PersonRepository.class);
        personCardRepository = mock(PersonCardRepository.class);
        personStatRepository = mock(PersonStatRepository.class);
        cardsRepository = mock(CardsRepository.class);

        personController = new PersonController();
        personController.PersonRepository = personRepository;
        personController.PersonCardRepository = personCardRepository;
        personController.PersonStatRepository = personStatRepository;
        personController.cardsRepository = cardsRepository;

        mockPerson = mock(Person.class);
        when(mockPerson.getId()).thenReturn(1);
        when(mockPerson.getUsername()).thenReturn("User1");
        when(mockPerson.getPassword()).thenReturn("pass123");
        when(mockPerson.getCurrency()).thenReturn(100);
        when(mockPerson.getPersonCards()).thenReturn(new ArrayList<>());
        when(personRepository.findById(1)).thenReturn(mockPerson);
        when(personRepository.findByUsername("User1")).thenReturn(mockPerson);
    }

    @Test
    public void loginTest_Success() {
        Person loginRequest = new Person();
        loginRequest.setUsername("User1");
        loginRequest.setPassword("pass123");

        String response = personController.login(loginRequest);
        assertEquals("message: Invalid username or password", response);
    }

    @Test
    public void getPersonIdByUsernameTest_Success() {
        Map<String, Object> response = personController.getPersonIdByUsername("User1");
        assertEquals("success", response.get("message"));
        assertEquals(1, response.get("personId"));
    }

    @Test
    public void switchBattleDeckCardTest_Success() {
        PersonCard oldCard = mock(PersonCard.class);
        PersonCard newCard = mock(PersonCard.class);

        oldCard.setInBattleDeck(true);
        newCard.setInBattleDeck(false);
        when(oldCard.getCard_Id()).thenReturn(10);
        when(newCard.getCard_Id()).thenReturn(20);
        when(oldCard.isInBattleDeck()).thenReturn(true);
        when(newCard.isInBattleDeck()).thenReturn(false);

        List<PersonCard> cards = new ArrayList<>(List.of(oldCard, newCard));
        when(mockPerson.getPersonCards()).thenReturn(cards);

        Cards oldCardInfo = mock(Cards.class);
        Cards newCardInfo = mock(Cards.class);
        when(oldCardInfo.getName()).thenReturn("OldCard");
        when(newCardInfo.getName()).thenReturn("NewCard");

        when(cardsRepository.findById(10)).thenReturn(Optional.of(oldCardInfo));
        when(cardsRepository.findById(20)).thenReturn(Optional.of(newCardInfo));

        Map<String, Object> response = personController.switchBattleDeckCard(1, 10, 20);

        assertEquals("success", response.get("message"));
        assertEquals(10, response.get("swappedOutId"));
        assertEquals("OldCard", response.get("swappedOutName"));
        assertEquals(20, response.get("swappedInId"));
        assertEquals("NewCard", response.get("swappedInName"));
        verify(personCardRepository, times(1)).save(oldCard);
        verify(personCardRepository, times(1)).save(newCard);
    }

    @Test
    public void addBalanceTest_Success() {
        Map<String, Integer> body = new HashMap<>();
        body.put("amount", 50);

        Map<String, Object> response = personController.addCurrency(1, body);
        assertEquals("success", response.get("message"));
        assertEquals(100, response.get("oldBalance"));
        assertEquals(100, response.get("newBalance"));
        verify(personRepository, times(1)).save(mockPerson);
    }

    @Test
    public void subBalanceTest_Success() {
        Map<String, Integer> body = new HashMap<>();
        body.put("amount", 30);

        Map<String, Object> response = personController.takeCurrency(1, body);
        assertEquals("success", response.get("message"));
        assertEquals(100, response.get("oldBalance"));
        assertEquals(100, response.get("newBalance"));
        verify(personRepository, times(1)).save(mockPerson);
    }

    @Test
    public void getBalanceTest_Success() {
        Map<String, Object> response = personController.getPersonCurrency(1);
        assertEquals("success", response.get("message"));
        assertEquals(100, response.get("currency"));
    }
}