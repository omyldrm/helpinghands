package be.kdg.pro3.helpinghands.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "EVENTS")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EVENT_ID")
    private Long id;

    @Column(name = "TITLE")
    private String title;

    @Column(name = "EVENT_DATE")
    private LocalDate eventDate;

    @Column(name = "MAX_VOLUNTEERS")
    private int maxVolunteers;


    @Enumerated(EnumType.STRING)
    @Column(name = "CATEGORY")
    private EventCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS")
    private Status status;

    @Column(name = "BANNER_URL")
    private String bannerUrl;

    @Column(name = "LOCATION")
    private String location;

    @ManyToOne(fetch = FetchType.LAZY) // data is fetched only when accessed for the first time.
    @JoinColumn(name = "ORGANIZATION_ID")
    private Organization organization;

    @ManyToMany
    @JoinTable(
            name = "EVENT_VOLUNTEERS",
            joinColumns = @JoinColumn(name = "EVENT_ID"),
            inverseJoinColumns = @JoinColumn(name = "VOLUNTEER_ID") )
    private List<Volunteer> volunteers = new ArrayList<>();

    public Event() {
    }

    public Event(String title, LocalDate eventDate, int maxVolunteers, EventCategory category, Status status, String bannerUrl, String location) {
        this.title = title;
        this.eventDate = eventDate;
        this.maxVolunteers = maxVolunteers;
        this.category = category;
        this.status = status;
        this.bannerUrl = bannerUrl;
        this.location = location;
    }

    // called by Organization.addEvent (1:N side)
    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    // called by Volunteer.addEvent (M:N side)
    public void addVolunteer(Volunteer volunteer) {
        this.volunteers.add(volunteer);
        volunteer.getEvents().add(this);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public int getMaxVolunteers() {
        return maxVolunteers;
    }

    public EventCategory getCategory() {
        return category;
    }

    public Status getStatus() {
        return status;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public Organization getOrganization() {
        return organization;
    }

    public List<Volunteer> getVolunteers() {
        return volunteers;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return String.format("Event #%d: %s | %s | %s | %s | org: %s | volunteers: %d/%d \n",
                id, title, eventDate, category, status,
                organization != null ? organization.getName() : "none",
                volunteers.size(), maxVolunteers);
    }
}