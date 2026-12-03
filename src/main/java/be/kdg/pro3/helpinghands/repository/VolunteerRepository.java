package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Volunteer;

import java.util.List;
import java.util.Optional;

public interface VolunteerRepository {
    public void addVolunteer(Volunteer volunteer);
    List<Volunteer> getAllVolunteers();
    List<Volunteer> getVolunteersByName(String name);
    Optional<Volunteer> getVolunteersById(Long id);
    List<Volunteer> getVolunteersByEvent(Long id);
    long nextId();
    boolean existsById(Long id);
    boolean deleteById(Long id);
}
