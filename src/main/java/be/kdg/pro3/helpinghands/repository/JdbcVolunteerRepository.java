package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Volunteer;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbc")
public class JdbcVolunteerRepository implements VolunteerRepository{
    private static final List<Volunteer> volunteers = new ArrayList<>();

    private final JdbcClient jdbcClient;

    public JdbcVolunteerRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // helper so the output is formatted from sql resultset to volunteer object
    private Volunteer mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Volunteer( rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email_address"),
                rs.getDate("birth_date") != null ? rs.getDate("birth_date").toLocalDate() : null,
                rs.getBoolean("is_student"), rs.getString("avatar_url"),
                rs.getLong("volunteer_id") );
    }

    public void addVolunteer(Volunteer volunteer) {
        jdbcClient.sql(""" 
                INSERT INTO volunteers (first_name, last_name, EMAIL_ADDRESS, birth_date, is_student, avatar_url)
                VALUES (:firstName, :lastName, :email, :birthDate, :isStudent, :avatarUrl)
                """)
                        .param("firstName", volunteer.getFirstName())
                        .param("lastName", volunteer.getLastName())
                        .param("email", volunteer.getEmail())
                        .param("birthDate", volunteer.getBirthDate())
                        .param("isStudent", volunteer.isStudent())
                        .param("avatarUrl", volunteer.getAvatarUrl())
                        .update();
    }

    public List<Volunteer> getAllVolunteers() {
        return jdbcClient.sql("SELECT * FROM volunteers")
                .query(this::mapRow)
                .list();
    }

    @Override
    public Optional<Volunteer> getVolunteersById(Long id) {
        return jdbcClient.sql("SELECT * FROM VOLUNTEERS WHERE VOLUNTEER_ID=:id")
                .param("id", id)
                .query(this::mapRow)
                .stream().findFirst();
    }

    @Override
    public List<Volunteer> getVolunteersByEvent(Long id) {
        return jdbcClient.sql("""
        SELECT v.*
        FROM volunteers v
        JOIN event_volunteers ev ON v.volunteer_id = ev.volunteer_id
        WHERE ev.event_id = :eventId
        """)
                .param("eventId", id)
                .query(this::mapRow)
                .list();

    }

    @Override
    public List<Volunteer> getVolunteersByName(String name) {
        return jdbcClient.sql(""" 
        SELECT *
        FROM volunteers
        WHERE LOWER(first_name) = LOWER(:name)
           OR LOWER(last_name) = LOWER(:name)
           OR LOWER(CONCAT(first_name, ' ', last_name)) = LOWER(:name)
        """)
                .param("name", name)
                .query(this::mapRow)
                .list();
    }

    @Override // just a dummy for the repo interface , not gonna actually be used
    public long nextId() {
        return volunteers.stream()
                .filter(v -> v.getId() != null)
                .mapToLong(Volunteer::getId)
                .max()
                .orElse(0) + 1;
    }

    @Override
    public boolean existsById(Long id) {
        Integer count = jdbcClient.sql("SELECT COUNT(*) FROM volunteers WHERE volunteer_id = :id")
                .param("id", id)
                .query(Integer.class)
                .single();
        return count > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        int rowsAffected = jdbcClient.sql("DELETE FROM VOLUNTEERS WHERE VOLUNTEER_ID = :id")
                .param("id", id)
                .update();
        return rowsAffected > 0;
    }
}
