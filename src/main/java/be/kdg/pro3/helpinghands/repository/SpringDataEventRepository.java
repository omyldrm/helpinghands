package be.kdg.pro3.helpinghands.repository;


import be.kdg.pro3.helpinghands.domain.Event;
import be.kdg.pro3.helpinghands.domain.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataEventRepository extends JpaRepository<Event, Long> {
    // custom @Query with join fetch (fixes LazyInitializationException)
    @Query("SELECT DISTINCT e FROM Event e LEFT JOIN FETCH e.organization")
    List<Event> findAllWithOrganization();

    @Query("SELECT e FROM Event e LEFT JOIN FETCH e.organization LEFT JOIN FETCH e.volunteers WHERE e.id = :id")
    Optional<Event> findByIdWithVolunteers(@Param("id") Long id);

    // derived query standard
    List<Event> findByCategory(EventCategory category);
    List<Event> findByOrganizationId(Long organizationId);
    List<Event> findByVolunteersId(Long volunteerId);
    List<Event> findByEventDate(LocalDate date);

}
