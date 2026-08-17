package onetoone.Services.Bans;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import onetoone.Services.Persons.Person;

/**
 * Represents Bans in the game.
 * @author Will
 */
@Entity
@Table(name = "bans",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"banUsername"})
        })

public class Bans {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int banId;

    private String banUsername;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "banned_by",
            nullable = false,
            unique = true)
    private Person banned_By;

    private String reason;

    protected Bans() {
    }

    public Bans(String banUsername, Person banned_By, String reason) {
        this.banUsername = banUsername;
        this.banned_By = banned_By;
        this.reason = reason;
    }

    public int getBanId() {
        return banId;
    }

    public void setBanId(int banId) {
        this.banId = banId;
    }

    public String getBanUsername() {
        return banUsername;
    }

    public void setBanUsername(String banUsername) {
        this.banUsername = banUsername;
    }

    @JsonIgnore
    public Person getBanned_By() {
        return banned_By;
    }

    public void setBanned_By(Person banned_By) {
        this.banned_By = banned_By;
    }

    @JsonProperty("bannedBy")
    public String getBannedByUsername() {
        return banned_By.getUsername();
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

}
