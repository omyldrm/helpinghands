package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Volunteer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataVolunteerRepository extends JpaRepository<Volunteer, Long> {
    List<Volunteer> findByFirstNameIgnoreCaseOrLastNameIgnoreCase(String firstName, String lastName);
    List<Volunteer> findByEventsId(Long eventId);
}
