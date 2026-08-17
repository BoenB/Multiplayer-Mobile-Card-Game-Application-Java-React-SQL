package onetoone.Services.Person_Stats;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import onetoone.Services.Persons.Person;

/**
 * @author Vivek Bengre
 * @author William Frommelt
 *
 */

@Table (
        name = "person_stats",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"person_id"}),
        }
)
@Entity
public class PersonStat {

    /*
     * The annotation @ID marks the field below as the primary key for the table created by springboot
     * The @GeneratedValue generates a value if not already present, The strategy in this case is to start from 1 and increment for each table
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;


    @OneToOne(fetch = FetchType.LAZY,
            optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

    private int level;

    private int gamesPlayed;

    private int gamesWon;

    protected PersonStat() {}

    public PersonStat(Person person) {
        this.person = person;
        this.level = 0;
        this.gamesPlayed = 0;
        this.gamesWon = 0;
    }
    // =============================== Getters and Setters for each field ================================== //

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

//    public int getPersonId() { return this.person.getId(); }

    public int getLevel() {return level;}

    public void setlevel(int level) { this.level = level;}

    public int getGamesPlayed() { return gamesPlayed;}

    public void setGamesPlayed(int gamesPlayed) {this.gamesPlayed = gamesPlayed;}

    public int getGamesWon() {return gamesWon;}

    public void setGamesWon(int gamesWon) {this.gamesWon = gamesWon;}

}


