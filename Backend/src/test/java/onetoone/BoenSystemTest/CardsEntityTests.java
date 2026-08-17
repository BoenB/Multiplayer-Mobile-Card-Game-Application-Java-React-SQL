package onetoone.BoenSystemTest;

import onetoone.Services.Cards.Cards;
import org.junit.Test;

import static org.junit.Assert.*;

public class CardsEntityTests {

    @Test
    public void testCardsConstructorsAndGettersSetters() {
        // Use the full constructor
        Cards card = new Cards("Dragon", 5, 6, 7, "picUrl", "battleUrl");

        // Test getters
        assertEquals("Dragon", card.getName());
        assertEquals(5, card.getAttack());
        assertEquals(6, card.getDefense());
        assertEquals(7, card.getHealth());
        assertEquals("picUrl", card.getPictureUrl());
        assertEquals("battleUrl", card.getBattlePictureUrl());

        // Test setters
        card.setName("Phoenix");
        card.setAttack(10);
        card.setDefense(12);
        card.setHealth(15);
        card.setPictureUrl("newPic");
        card.setBattlePictureUrl("newBattlePic");
        card.setCardId(99);

        assertEquals("Phoenix", card.getName());
        assertEquals(10, card.getAttack());
        assertEquals(12, card.getDefense());
        assertEquals(15, card.getHealth());
        assertEquals("newPic", card.getPictureUrl());
        assertEquals("newBattlePic", card.getBattlePictureUrl());
        assertEquals(99, card.getCardId());

        // Test default constructor
        Cards emptyCard = new Cards();
        assertNotNull(emptyCard); // just ensure it can be instantiated
    }
}




