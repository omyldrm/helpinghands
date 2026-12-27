package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Organization;
import be.kdg.pro3.helpinghands.domain.Volunteer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@Profile("jpa")
public class JpaVolunteerRepository implements VolunteerRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void addVolunteer(Volunteer volunteer) {
        em.persist(volunteer);
    }

    @Override
    public List<Volunteer> getAllVolunteers() {
        return em.createQuery("SELECT v FROM Volunteer v", Volunteer.class).getResultList();
    }

    @Override
    public List<Volunteer> getVolunteersByName(String name) {
        return em.createQuery("SELECT v FROM Volunteer v WHERE CONCAT(v.firstName, ' ', v.lastName) = :name", Volunteer.class).setParameter("name", name).getResultList();
    }

    @Override
    public Optional<Volunteer> getVolunteersById(Long id) {
        return Optional.ofNullable(em.find(Volunteer.class, id));
    }

    @Override
    public List<Volunteer> getVolunteersByEvent(Long id) {
        return em.createQuery("SELECT v FROM Event e JOIN e.volunteers v WHERE e.id = :id", Volunteer.class)
                .setParameter("id", id)
                .getResultList();
    }

    @Override
    public boolean existsById(Long id) {
        return em.find(Volunteer.class, id) != null;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        Volunteer vol = em.find(Volunteer.class, id);
        if (vol != null) {
            em.remove(vol);
            log.info("Volunteer with id {} removed successfully", id);
            return true;
        }
        log.warn("Failed to remove volunteer: no volunteer found with id {}", id);
        return false;
    }
}
