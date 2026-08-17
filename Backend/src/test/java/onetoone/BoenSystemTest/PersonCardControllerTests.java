package onetoone.BoenSystemTest;

import onetoone.Controllers.PersonCardController;
import onetoone.Services.Cards.CardsRepository;
import onetoone.Services.Person_Cards.PersonCardRepository;
import onetoone.Services.Persons.PersonRepository;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class PersonCardControllerTests {

    private PersonCardController personCardController;
    private PersonRepository personRepository;
    private PersonCardRepository personCardRepository;
    private CardsRepository cardsRepository;

    @Before
    public void setUp() {
        personRepository = mock(PersonRepository.class);
        personCardRepository = mock(PersonCardRepository.class);
        cardsRepository = mock(CardsRepository.class);
        personCardController = new PersonCardController();
        personCardController.PersonRepository = personRepository;
        personCardController.PersonCardRepository = personCardRepository;
        personCardController.cardsRepository = cardsRepository;

        when(personRepository.findById(1)).thenReturn(new onetoone.Services.Persons.Person() {{
            setId(1);
            setUsername("TestUser");
        }});
        when(cardsRepository.findAll()).thenReturn(new ArrayList<>());
    }

    @Test
    public void unlockRandomCardTest() {
        Map<String, Object> response = personCardController.unlockRandomCard(1);
        assertEquals(true, response.containsKey("message"));
    }

    @Test
    public void unlockAllCardsTest() {
        Map<String, Object> response = personCardController.unlockAllCards(1);
        assertEquals(true, response.containsKey("message"));
    }

    @Test
    public void lockAllCardsTest() {
        Map<String, Object> response = personCardController.lockAllCards(1);
        assertEquals(true, response.containsKey("message"));
    }

    @Test
    public void getPersonCardsTest() {
        List<Map<String, Object>> result = personCardController.getPersonCards(1);
        assertEquals(true, result instanceof List);
    }
}





