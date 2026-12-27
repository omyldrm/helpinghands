package be.kdg.pro3.helpinghands.service;

import be.kdg.pro3.helpinghands.domain.*;
import be.kdg.pro3.helpinghands.repository.EventRepository;
import be.kdg.pro3.helpinghands.repository.OrganizationRepository;
import be.kdg.pro3.helpinghands.repository.VolunteerRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class DefaultEventService implements EventService{
    private final EventRepository eventRepository;
    private final OrganizationRepository organizationRepository;
    private final VolunteerRepository volunteerRepository;

    public DefaultEventService(EventRepository eventRepository, OrganizationRepository organizationRepository, VolunteerRepository volunteerRepository) {
        this.eventRepository = eventRepository;
        this.organizationRepository = organizationRepository;
        this.volunteerRepository = volunteerRepository;
    }

    @Override
    public void addEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event can't be empty.");
        }
        if (event.getTitle() == null || event.getTitle().isBlank()) {
            throw new IllegalArgumentException("An event needs a title.");
        }
        if (event.getEventDate() == null) {
            throw new IllegalArgumentException("An event needs a date.");
        }
        if (event.getCategory() == null) {
            throw new IllegalArgumentException("An event needs a category.");
        }
        if (event.getMaxVolunteers() <= 0) {
            throw new IllegalArgumentException("Max volunteers must be greater than 0.");
        }
        eventRepository.addEvent(event);
    }

    @Override
    public Event createEvent(String title, LocalDate date, int maxVolunteers, EventCategory category,
                             Status status, String location, Long organizationId) {
        Organization organization = organizationRepository.getAllOrganizations().stream()
                .filter(o -> Objects.equals(o.getId(), organizationId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No organization found with ID " + organizationId + "."));

        Event event = new Event(title, date, maxVolunteers, category, status, null, location);
        addEvent(event);
        organization.addEvent(event);
        return event;
    }

    @Override
    public List<Event> getAllEvents() {
        return eventRepository.getAllEvents();
    }

    @Override
    public List<Event> getEventsByType(EventCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("Choose a category.");
        }
        return eventRepository.getEventsByType(category);
    }

    @Override
    public List<Event> getEventsByDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Choose a date.");
        }
        return eventRepository.getEventsByDate(date);
    }

    @Override
    public List<Event> getEventsByVolunteer(Long volunteerId) {
        if (volunteerId == null) {
            throw new IllegalArgumentException("Volunteer ID can't be null.");
        }
        return eventRepository.getEventsByVolunteer(volunteerId);
    }

    @Override
    public List<Event> getEventsByOrg(Long id) {
        if (id == null || !organizationRepository.existsById(id)) {
            throw new IllegalArgumentException("No organization found with ID " + id + ".");
        }
        return eventRepository.getEventsByOrg(id);
    }

    @Override
    public Event getEventById(Long id) {
        return eventRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Event not found with ID: " + id));
    }

    @Override
    public boolean deleteEvent(Long id) {
        return eventRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void registerVolunteer(Long eventId, Long volunteerId) {
        Event event = getEventById(eventId);
        Volunteer volunteer = volunteerRepository.getVolunteersById(volunteerId)
                .orElseThrow(() -> new IllegalArgumentException("Volunteer not found with ID: " + volunteerId));

        if (event.getVolunteers().stream().anyMatch(v -> Objects.equals(v.getId(), volunteerId))) {
            throw new IllegalArgumentException("This volunteer is already registered.");
        }
        if (event.getVolunteers().size() >= event.getMaxVolunteers()) {
            throw new IllegalArgumentException("This event is full.");
        }
        event.addVolunteer(volunteer);
    }
}