package onetoone.Services.Persons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import jakarta.persistence.criteria.CriteriaBuilder;
import onetoone.Services.Bans.Bans;
import onetoone.Services.Person_Cards.PersonCard;
import onetoone.Services.Person_Stats.PersonStat;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 *
 * @author Vivek Bengre
 * @author William Frommelt
 */

@Table(
        name = "person",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"username"}),
                @UniqueConstraint(columnNames = {"emailId"}),
        }
)
@Entity
public class Person {

     /*
     * The annotation @ID marks the field below as the primary key for the table created by springboot
     * The @GeneratedValue generates a value if not already present, The strategy in this case is to start from 1 and increment for each table
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String username;

    private String emailId;

    private String password;

    @OneToMany(
            mappedBy = "person",            // tell Hibernate the FK lives in PersonCard.person
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    private List<PersonCard> personCards = new ArrayList<>();
    @Transient
    private List<PersonCard> battleDeck = new ArrayList<>();
    @Transient
    private List<PersonCard> displayCards = new ArrayList<>();

    @OneToOne(mappedBy = "person",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY,
            optional = false)
    private PersonStat stats;

    @ElementCollection
    @CollectionTable(
            name = "person_friend_ids",
            joinColumns = @JoinColumn(name = "person_id")
    )
    @Column(name = "friend_id")
    private Set<Integer> friendsList  = new HashSet<>();

    @OneToOne(mappedBy = "banned_By",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY,
            optional = false)
    @JsonIgnore
    private Bans ban;
    @Column(nullable = false)
    private int currency = 0;

    @Column(nullable = false)
    private boolean admin = false;

    @Column(nullable = false)
    private boolean moderator = false;

    public Person() {}

    public Person(String username, String emailId, String password) {
        this.username = username;
        this.emailId = emailId;
        this.password = password;
        this.stats = new PersonStat(this);
    }


    // =============================== Getters and Setters for each field ================================== //

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getUsername(){
        return username;
    }

    public void setUsername(String username){
        this.username = username;
    }

    public String getEmailId(){
        return emailId;
    }

//    public void setEmailId(String emailId){
//        this.emailId = emailId;
//    }

    public String getPassword(){
        return password;
    }

    public void setPassword(String password){
        this.password = password;
    }

    public List<PersonCard> getPersonCards() {
        return personCards;
    }

//    public void setPersonCards(List<PersonCard> personCards) {
//        this.personCards = personCards;
//    }

    public List<PersonCard> getBattleDeck() {
        List<PersonCard> battleDeck = new ArrayList<>();
        for (PersonCard personCard : personCards) {
            if (personCard.isInBattleDeck()) {
                battleDeck.add(personCard);
            }
        }
        this.battleDeck = battleDeck;
        return battleDeck;
    }

    public void setDisplayDeck( List<PersonCard> displayCards) { this.displayCards = displayCards;
    }

    public List<PersonCard> getDisplayDeck() { return this.displayCards;
    }

//    public PersonStat getPersonStat() { return stats;}

//    public void setPersonStat(PersonStat personStat) { this.stats = personStat;}

    public Set<Integer> getFriendsList() {
        return friendsList;
    }

    public boolean addFriend(Integer friend) {
        if (friend == null || friend == this.id) return false;
        return friendsList.add(friend);
    }

//    public boolean removeFriend(Integer friendId) {
//        if (friendId == null) return false;
//        return friendsList.remove(friendId);
//    }

//    public Bans getBan() {
//        return ban;
//    }

//    public void setBan(Bans ban) {
//        this.ban = ban;
//    }

    public int getCurrency() { return currency; }

    public void setCurrency(int currency) { this.currency = currency; }

    public boolean spendCurrency(int amount) {
        if (currency >= amount) {
            currency -= amount;
            return true;
        }
        return false;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public boolean isModerator() {
        return moderator;
    }

    public void setModerator(boolean moderator) {
        this.moderator = moderator;
    }
}


