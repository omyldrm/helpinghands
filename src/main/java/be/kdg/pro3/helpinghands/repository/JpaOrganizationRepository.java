package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Organization;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("jpa")
public class JpaOrganizationRepository implements OrganizationRepository {
    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Organization> getAllOrganizations() {
        return
    }

}