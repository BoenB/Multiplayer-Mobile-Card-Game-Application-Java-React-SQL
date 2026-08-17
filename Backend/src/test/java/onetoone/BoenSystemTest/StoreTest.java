package onetoone.BoenSystemTest;

import onetoone.Services.Cards.Cards;
import onetoone.Services.Store.Store;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class StoreTest {

    @Test
    void testConstructorAndGetters() {
        Cards card = new Cards();
        card.setName("TestCard");
        card.setAttack(5);
        card.setDefense(5);
        Store store = new Store(card, 500);
        Assertions.assertEquals(card, store.getCard());
        Assertions.assertEquals(500, store.getPrice());
    }

    @Test
    void testSetters() {
        Cards card1 = new Cards();
        card1.setName("CardA");
        Cards card2 = new Cards();
        card2.setName("CardB");
        Store store = new Store(card1, 100);
        store.setCard(card2);
        store.setPrice(250);
        Assertions.assertEquals(card2, store.getCard());
        Assertions.assertEquals(250, store.getPrice());
    }

    @Test
    void testDefaultConstructor() {
        Store store = new Store();
        Assertions.assertEquals(0, store.getId());
        Assertions.assertNull(store.getCard());
        Assertions.assertEquals(0, store.getPrice());
    }
}




