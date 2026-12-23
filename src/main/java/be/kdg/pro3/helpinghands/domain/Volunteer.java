package be.kdg.pro3.helpinghands.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "VOLUNTEERS" )
public class Volunteer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "VOLUNTEER_ID")
    private Long id;

    @Column(name = "FIRST_NAME")
    private String firstName;

    @Column(name = "LAST_NAME")
    private String lastName;

    @Column(name = "EMAIL_ADDRESS")
    private String email;

    @Column(name = "BIRTH_DATE")
    private LocalDate birthDate;

    @Column(name = "IS_STUDENT")
    private boolean isStudent;

    @Column(name = "AVATAR_URL")
    private String avatarUrl;

    @ManyToMany(mappedBy = "VOLUNTEERS")
    private List<Event> events = new ArrayList<>();

    public Volunteer() {
    }

    public Volunteer(String firstName, String lastName, String email,
                     LocalDate birthDate, boolean isStudent, String avatarUrl, long id) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.birthDate = birthDate;
        this.isStudent = isStudent;
        this.avatarUrl = avatarUrl;
        this.id = id;
    }

    // M:N — connect this volunteer to an event (sets both sides)
    public void addEvent(Event event) {
        event.addVolunteer(this);
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public boolean isStudent() {
        return isStudent;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public List<Event> getEvents() {
        return events;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return String.format("Volunteer #%d: %s %s | %s | born %s | %s | events: %d",
                id, firstName, lastName, email, birthDate,
                isStudent ? "student" : "not a student",
                events.size());
    }
}