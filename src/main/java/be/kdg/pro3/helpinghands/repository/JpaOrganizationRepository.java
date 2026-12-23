package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Organization;
import be.kdg.pro3.helpinghands.domain.Volunteer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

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
        Long count = em.createQuery( "SELECT COUNT(o) FROM Organization o WHERE o.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
        return count > 0;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        Organization org = em.find(Organization.class, id);
        if (org != null) {
            em.remove(org);
            return true;
        }
        return false;
    }
}