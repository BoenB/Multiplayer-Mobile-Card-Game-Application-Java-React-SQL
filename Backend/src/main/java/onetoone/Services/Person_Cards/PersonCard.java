package onetoone.Services.Person_Cards;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import onetoone.Services.Persons.Person;
import onetoone.Services.Cards.Cards;

/**
 * @author Vivek Bengre
 * @author William Frommelt
 *
 */

@Table (
        name = "person_cards",
        uniqueConstraints = {
        @UniqueConstraint(columnNames = {"card_id", "person_id"}),
        }
)
@Entity
public class PersonCard {

    /*
     * The annotation @ID marks the field below as the primary key for the table created by springboot
     * The @GeneratedValue generates a value if not already present, The strategy in this case is to start from 1 and increment for each table
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", referencedColumnName = "cardId", nullable = false)
    private Cards card;

    @Column(nullable = false)
    private boolean inBattleDeck = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id")
    @JsonIgnore
    private Person person;

    protected PersonCard() {}

    public PersonCard(Cards card, Person person) {
        this.card = card;
        this.person = person;
    }
    // =============================== Getters and Setters for each field ================================== //

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public int getCard_Id() {return card.getCardId(); }

    public void setCard_Id(int card_id) { this.card.setCardId(card_id); }

    public boolean isInBattleDeck() { return inBattleDeck; }

    public void setInBattleDeck(boolean inBattleDeck) { this.inBattleDeck = inBattleDeck; }

    public int getPersonId() {return person.getId(); }

    public void setPersonId(int id) { this.person.setId(id); }

}


