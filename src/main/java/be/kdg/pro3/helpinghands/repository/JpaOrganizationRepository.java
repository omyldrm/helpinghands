package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Organization;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@Profile("jpa")
public class JpaOrganizationRepository implements OrganizationRepository {
    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Organization> getAllOrganizations() {
        return em.createQuery("SELECT o FROM Organization o", Organization.class)
                .getResultList();
    }

    @Override
    public Optional<Organization> getOrganizationById(Long id){
        return Optional.ofNullable(em.find(Organization.class, id));
    }

    @Override
    @Transactional
    public void addOrganization(Organization organization){
        em.persist(organization);
    }

    @Override
    public boolean existsById(Long id) {
        return em.find(Organization.class, id) != null;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        Organization org = em.find(Organization.class, id);
        if (org != null) {
            em.remove(org);
            log.info("Organization with id {} removed successfully", id);
            return true;
        }
        log.warn("Failed to remove organization: no organization found with id {}", id);
        return false;
    }
}