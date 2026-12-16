package be.kdg.pro3.helpinghands.repository;


import be.kdg.pro3.helpinghands.domain.Event;
import be.kdg.pro3.helpinghands.domain.EventCategory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
    void addEvent(Event event);
    List<Event> getAllEvents();
    List<Event> getEventsByType(EventCategory category);
    List<Event> getEventsByOrg(Long id);
    List<Event> getEventsByVolunteer(Long volunteerId);
    List<Event> getEventsByDate(LocalDate date);
    boolean existsById(Long id);
    long nextId();
    Optional<Event> findById(Long id);
    boolean deleteById(Long id);
}
