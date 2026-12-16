package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Event;
import be.kdg.pro3.helpinghands.domain.EventCategory;
import be.kdg.pro3.helpinghands.domain.Status;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jdbc")
public class JdbcEventRepository implements EventRepository {
    private static final List<Event> events = new ArrayList<>();

    private final JdbcClient jdbcClient;

    public JdbcEventRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    private Event mapRow(ResultSet rs, int rowNum) throws SQLException {
        String categoryStr = rs.getString("category");
        String statusStr = rs.getString("status");
        return new Event(
                rs.getString("title"),
                rs.getDate("event_date") != null ? rs.getDate("event_date").toLocalDate() : null,
                rs.getInt("max_volunteers"),
                categoryStr != null ? EventCategory.valueOf(categoryStr) : null,
                statusStr != null ? Status.valueOf(statusStr) : null,
                rs.getString("banner_url"),
                rs.getLong("event_id"),
                rs.getString("location"));
    }

    @Override
    public void addEvent(Event event) {
        jdbcClient.sql("""
                        INSERT INTO events (title, event_date, category, location, status, banner_url, max_volunteers, organization_id)
                        VALUES (:title, :eventDate, :category, :location, :status, :bannerUrl, :maxVolunteers, :organizationId)
                        """)
                .param("title", event.getTitle())
                .param("eventDate", event.getEventDate())
                .param("category", event.getCategory() != null ? event.getCategory().toString() : null)
                .param("location", event.getLocation())
                .param("status", event.getStatus() != null ? event.getStatus().toString() : null)
                .param("bannerUrl", event.getBannerUrl())
                .param("maxVolunteers", event.getMaxVolunteers())
                .param("organizationId", event.getOrganization().getId())
                .update();
    }

    @Override
    public List<Event> getAllEvents() {
        return jdbcClient.sql("""
                SELECT *
                FROM events
                """).query(this::mapRow).stream().toList();
    }

    @Override
    public List<Event> getEventsByType(EventCategory category) {
        return jdbcClient.sql("""
        SELECT *
        FROM EVENTS
        WHERE CATEGORY = :category
        """).param("category", category).query(this::mapRow).stream().toList();
    }

    @Override
    public List<Event> getEventsByOrg(Long id) {
        return jdbcClient.sql("""
        SELECT *
        FROM EVENTS
        WHERE ORGANIZATION_ID = :id
        """).param("id", id).query(this::mapRow).stream().toList();
    }

    @Override
    public List<Event> getEventsByVolunteer(Long volunteerId) {
        return jdbcClient.sql("""
        SELECT e.*
        FROM events e
        JOIN event_volunteers ev ON e.event_id = ev.event_id
        WHERE ev.volunteer_id = :volunteerId
        """).param("volunteerId", volunteerId) .query(this::mapRow) .list();
    }

    @Override
    public List<Event> getEventsByDate(LocalDate date) {
        return jdbcClient.sql("""
        SELECT *
        FROM events
        WHERE event_date = :date
        """).param("date", date).query(this::mapRow).stream().toList();
    }

    @Override
    public boolean existsById(Long id) {
        int count = jdbcClient.sql("SELECT COUNT(*) FROM events WHERE event_id = :id")
                .param("id", id)
                .query(Integer.class)
                .single();
        return count > 0;
    }

    // need this to know that next free ID = highest existing ID + 1
    @Override
    public long nextId() {
        return events.stream()
                .filter(e -> e.getId() != null)
                .mapToLong(Event::getId)
                .max()
                .orElse(0) + 1;
        // skips events without an ID, turns the rest into numbers, takes the max and adds 1
    }

    @Override
    public Optional<Event> findById(Long id) {
        return jdbcClient.sql("""
        SELECT *
        FROM events
        WHERE EVENT_ID = :id
        """).param("id", id).query(this::mapRow).stream().findFirst();
    }

    @Override
    public boolean deleteById(Long id) {
        int rowsAffected = jdbcClient.sql("DELETE FROM events WHERE event_id = :id")
                .param("id", id)
                .update();
        return rowsAffected > 0;
    }
}
