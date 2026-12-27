package be.kdg.pro3.helpinghands.repository;


import be.kdg.pro3.helpinghands.domain.Event;
import be.kdg.pro3.helpinghands.domain.EventCategory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@Profile("jpa")
public class JpaEventRepository implements EventRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void addEvent(Event event) {
        if (event != null) {
            em.persist(event);
        } else {
            log.warn("Event couldn't be added");
        }
    }

    @Override
    public List<Event> getAllEvents() {
        return em.createQuery("SELECT e FROM Event e", Event.class).getResultList();
    }

    @Override
    public List<Event> getEventsByType(EventCategory category) {
        return em.createQuery("SELECT e FROM Event e WHERE e.category = :cat", Event.class)
                .setParameter("cat", category)
                .getResultList();
    }

    @Override
    public List<Event> getEventsByOrg(Long id) {
        return em.createQuery("SELECT e FROM Event e WHERE organization = :id", Event.class)
                .setParameter("id", id).getResultList();
    }

    @Override
    public List<Event> getEventsByVolunteer(Long volunteerId) {
        return em.createQuery( "SELECT e FROM Event e JOIN e.volunteers v WHERE v.id = :id", Event.class)
                .setParameter("id", volunteerId)
                .getResultList();
    }

    @Override
    public List<Event> getEventsByDate(LocalDate date) {
        return em.createQuery("SELECT e FROM Event e WHERE e.eventDate = :date", Event.class)
                .setParameter("date", date)
                .getResultList();
    }

    @Override
    public boolean existsById(Long id) {
        return em.find(Event.class, id) != null;
    }

    @Override
    public Optional<Event> findById(Long id) {
        return em.createQuery("SELECT e FROM Event e LEFT JOIN FETCH e.organization WHERE e.id = :id", Event.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        Event event = em.find(Event.class, id);
        if (event != null) {
            em.remove(event);
            log.info("Event with id {} removed successfully", id);
            return true;
        }
        log.warn("Failed to remove event: no event found with id {}", id);
        return false;
    }
}
