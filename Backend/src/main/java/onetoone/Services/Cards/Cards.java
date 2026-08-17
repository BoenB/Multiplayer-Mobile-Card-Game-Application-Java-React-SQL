package onetoone.Services.Cards;

import jakarta.persistence.*;
import onetoone.Services.Person_Cards.PersonCard;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a card in the game.
 * @author Boen
 */
@Entity
@Table(name = "cards")
public class Cards {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int cardId;

    private String name;

    private int attack;

    private int defense;

    private int health;

    private String pictureUrl;

    private String battlePictureUrl;

    @OneToMany(
            mappedBy = "card",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PersonCard> personCards = new ArrayList<>();

    public Cards() {
    }

    public Cards(String name, int attack, int defense, int health, String pictureUrl, String battlePictureUrl) {
        this.name = name;
        this.attack = attack;
        this.defense = defense;
        this.health = health;
        this.pictureUrl = pictureUrl;
        this.battlePictureUrl = battlePictureUrl;
    }

    public int getCardId() {
        return cardId;
    }

    public void setCardId(int cardId) {
        this.cardId = cardId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAttack() {
        return attack;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        this.defense = defense;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public String getPictureUrl() {
        return pictureUrl;
    }

    public void setPictureUrl(String pictureUrl) {
        this.pictureUrl = pictureUrl;
    }

    public String getBattlePictureUrl() { return battlePictureUrl; }
    public void setBattlePictureUrl(String battlePictureUrl) { this.battlePictureUrl = battlePictureUrl; }
}
