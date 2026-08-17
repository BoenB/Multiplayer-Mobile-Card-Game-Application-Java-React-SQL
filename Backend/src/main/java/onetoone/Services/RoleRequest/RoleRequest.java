package onetoone.Services.RoleRequest;

import jakarta.persistence.*;
import onetoone.Services.Persons.Person;

@Entity
@Table(name = "role_request")
public class RoleRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // link to person
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

    // what they are asking for
    private boolean admin;
    private boolean moderator;

    // why they want it
    private String reason;

    public RoleRequest() {}

    public RoleRequest(Person person, boolean admin, boolean moderator, String reason) {
        this.person = person;
        this.admin = admin;
        this.moderator = moderator;
        this.reason = reason;
    }

    public int getId() {
        return id;
    }

    public Person getPerson() {
        return person;
    }

    public boolean isAdmin() {
        return admin;
    }

    public boolean isModerator() {
        return moderator;
    }

    public String getReason() {
        return reason;
    }
}

