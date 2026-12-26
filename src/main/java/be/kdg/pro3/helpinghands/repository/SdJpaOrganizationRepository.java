package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Organization;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("sd-jpa")
public class SdJpaOrganizationRepository implements OrganizationRepository{
    private final SpringDataOrganizationRepository springDataRepo;

    public SdJpaOrganizationRepository(SpringDataOrganizationRepository springDataRepo) {
        this.springDataRepo = springDataRepo;
    }

    @Override
    public void addOrganization(Organization organization) {
        springDataRepo.save(organization);
    }

    @Override
    public List<Organization> getAllOrganizations() {
        return springDataRepo.findAllWithEvents();
    }

    @Override
    public boolean existsById(Long id) {
        return springDataRepo.existsById(id);
    }

    @Override
    public boolean deleteById(Long id) {
        if (springDataRepo.existsById(id)) {
            springDataRepo.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public Optional<Organization> getOrganizationById(Long id) {
       return springDataRepo.findById(id);
    }
}
