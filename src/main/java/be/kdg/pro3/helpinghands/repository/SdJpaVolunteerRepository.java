package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Volunteer;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("sd-jpa")
public class SdJpaVolunteerRepository implements VolunteerRepository {
    private SpringDataVolunteerRepository springDataVolunteerRepository;

    public SdJpaVolunteerRepository(SpringDataVolunteerRepository springDataVolunteerRepository) {
        this.springDataVolunteerRepository = springDataVolunteerRepository;
    }

    @Override
    public void addVolunteer(Volunteer volunteer) {
        springDataVolunteerRepository.save(volunteer);
    }

    @Override
    public List<Volunteer> getAllVolunteers() {
        return springDataVolunteerRepository.findAll();
    }

    @Override
    public List<Volunteer> getVolunteersByName(String name) {
        return springDataVolunteerRepository.findByFirstNameIgnoreCaseOrLastNameIgnoreCase(name, name);
    }

    @Override
    public Optional<Volunteer> getVolunteersById(Long id) {
        return springDataVolunteerRepository.findById(id);
    }

    @Override
    public List<Volunteer> getVolunteersByEvent(Long id) {
        return springDataVolunteerRepository.findByEventsId(id);
    }

    @Override
    public boolean existsById(Long id) {
        return springDataVolunteerRepository.existsById(id);
    }

    @Override
    public boolean deleteById(Long id) {
        if (springDataVolunteerRepository.existsById(id)) {
            springDataVolunteerRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
