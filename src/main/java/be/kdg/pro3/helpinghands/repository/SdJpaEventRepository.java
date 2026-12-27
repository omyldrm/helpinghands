package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Event;
import be.kdg.pro3.helpinghands.domain.EventCategory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("sd-jpa")
public class SdJpaEventRepository implements EventRepository {
    private SpringDataEventRepository springDataEventRepository;

    public SdJpaEventRepository(SpringDataEventRepository springDataEventRepository) {
        this.springDataEventRepository = springDataEventRepository;
    }

    @Override
    public void addEvent(Event event) {
        springDataEventRepository.save(event);
    }

    @Override
    public List<Event> getAllEvents() {
        return springDataEventRepository.findAllWithOrganization();
    }

    @Override
    public List<Event> getEventsByType(EventCategory category) {
        return springDataEventRepository.findByCategory(category);
    }

    @Override
    public List<Event> getEventsByOrg(Long id) {
        return springDataEventRepository.findByOrganizationId(id);
    }

    @Override
    public List<Event> getEventsByVolunteer(Long volunteerId) {
        return springDataEventRepository.findByVolunteersId(volunteerId);
    }

    @Override
    public List<Event> getEventsByDate(LocalDate date) {
        return springDataEventRepository.findByEventDate(date);
    }

    @Override
    public boolean existsById(Long id) {
        return springDataEventRepository.existsById(id);
    }

    @Override
    public Optional<Event> findById(Long id) {
        return springDataEventRepository.findByIdWithVolunteers(id);
    }

    @Override
    public boolean deleteById(Long id) {
        if (springDataEventRepository.existsById(id)) {
            springDataEventRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
