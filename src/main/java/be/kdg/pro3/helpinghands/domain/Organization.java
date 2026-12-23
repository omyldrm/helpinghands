package be.kdg.pro3.helpinghands.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "ORGANIZATIONS")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ORGANIZATION_ID")
    private Long id;

    @Column(name = "NAME")
    private String name;

    @Column(name = "FOUNDED_DATE")
    private LocalDate foundedDate;

    @Column(name = "AVERAGE_RATING")
    private double averageRating;

    @Column(name = "IS_VERIFIED")
    private boolean isVerified;

    @Column(name = "LOGO_URL")
    private String logoUrl;

    @OneToMany(mappedBy = "organization", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Event> events = new ArrayList<>();

    public Organization() {
    }

    public Organization(String name, LocalDate foundedDate, double averageRating,
                        boolean isVerified, String logoUrl, Long id) {
        this.name = name;
        this.foundedDate = foundedDate;
        this.averageRating = averageRating;
        this.isVerified = isVerified;
        this.logoUrl = logoUrl;
        this.id = id;
    }

    // 1:N — add an Event to this Organization (sets both sides)
    public void addEvent(Event event) {
        this.events.add(event);
        event.setOrganization(this);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getFoundedDate() {
        return foundedDate;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public List<Event> getEvents() {
        return events;
    }


    @Override
    public String toString() {
        return String.format("Organization #%d: %s | founded %s | rating %.1f | %s | events: %d",
                id, name, foundedDate, averageRating,
                isVerified ? "verified" : "not verified",
                events.size());
    }
}