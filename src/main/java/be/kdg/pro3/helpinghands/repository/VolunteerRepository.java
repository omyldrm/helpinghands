package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Volunteer;

import java.util.List;

public interface VolunteerRepository {
    public void addVolunteer(Volunteer volunteer);
    List<Volunteer> getAllVolunteers();
    List<Volunteer> getVolunteersByName(String name);
    List<Volunteer> getVolunteersById(Long id);
    List<Volunteer> getVolunteersByEvent(Long id);
    long nextId();
    boolean existsById(Long id);
}
