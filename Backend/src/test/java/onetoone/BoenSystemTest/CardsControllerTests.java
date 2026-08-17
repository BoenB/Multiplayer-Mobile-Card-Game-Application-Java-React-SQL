package onetoone.BoenSystemTest;

import onetoone.Controllers.CardsController;
import onetoone.Services.Cards.Cards;
import onetoone.Services.Cards.CardsRepository;
import onetoone.Services.Store.Store;
import onetoone.Services.Store.StoreRepository;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CardsControllerTests {

    private CardsController controller;
    private CardsRepository cardsRepository;
    private StoreRepository storeRepository;

    @Before
    public void setUp() {
        cardsRepository = mock(CardsRepository.class);
        storeRepository = mock(StoreRepository.class);

        controller = new CardsController();
        controller.cardsRepository = cardsRepository;
        controller.storeRepository = storeRepository;
    }

    @Test
    public void createCardTest() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", "TestCard");
        body.put("attack", 5);
        body.put("defense", 4);
        body.put("health", 6);
        body.put("pictureUrl", "pic");
        body.put("battlePictureUrl", "battlePic");

        Map<String, String> response = controller.createCard(body);
        assertEquals("Card created successfully", response.get("message"));
        verify(cardsRepository, times(1)).save(any(Cards.class));
    }

    @Test
    public void getAllCardsTest() {
        Cards card = new Cards("A",1,1,1,"p","bp");
        when(cardsRepository.findAll()).thenReturn(List.of(card));

        List<Cards> result = controller.getAllCards();
        assertEquals(1, result.size());
    }

    @Test
    public void getCardByIdTest() {
        Cards card = new Cards("A",1,1,1,"p","bp");
        when(cardsRepository.findById(1)).thenReturn(Optional.of(card));

        ResponseEntity<?> response = controller.getCardById(1);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(card, response.getBody());
    }

    @Test
    public void updateCardTest() {
        Cards card = new Cards("A",1,1,1,"p","bp");
        when(cardsRepository.findById(1)).thenReturn(Optional.of(card));

        Map<String, Object> body = new HashMap<>();
        body.put("attack", 10);
        ResponseEntity<Map<String,String>> response = controller.updateCard(1, body);

        assertEquals("Card updated successfully", response.getBody().get("message"));
        assertEquals(10, card.getAttack());
        verify(cardsRepository, times(1)).save(card);
    }

    /*@Test
    public void deleteCardTest() {
        when(cardsRepository.existsById(1)).thenReturn(true);
        Store storeEntry = mock(Store.class);
        when(storeRepository.findByCard_CardId(1)).thenReturn(storeEntry);

        ResponseEntity<Map<String,String>> response = controller.deleteCard(1);
        assertEquals("Card deleted successfully", response.getBody().get("message"));
        verify(storeRepository, times(1)).delete(storeEntry);
        verify(cardsRepository, times(1)).deleteById(1);
    }*/

    @Test
    public void getCardPictureUrlTest() {
        Cards card = new Cards("A",1,1,1,"pic","bp");
        when(cardsRepository.findById(1)).thenReturn(Optional.of(card));

        ResponseEntity<Map<String,String>> response = controller.getCardPictureUrl(1);
        assertEquals("pic", response.getBody().get("pictureUrl"));
    }

    @Test
    public void getCardBattlePictureUrlTest() {
        Cards card = new Cards("A",1,1,1,"pic","battlePic");
        when(cardsRepository.findById(1)).thenReturn(Optional.of(card));

        ResponseEntity<Map<String,String>> response = controller.getCardBattlePictureUrl(1);
        assertEquals("battlePic", response.getBody().get("battlePictureUrl"));
    }
}




