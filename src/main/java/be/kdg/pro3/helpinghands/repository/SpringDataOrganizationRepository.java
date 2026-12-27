package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataOrganizationRepository extends JpaRepository<Organization, Long> {

    @Query("SELECT DISTINCT o FROM Organization o LEFT JOIN FETCH o.events")
    List<Organization> findAllWithEvents();
}
