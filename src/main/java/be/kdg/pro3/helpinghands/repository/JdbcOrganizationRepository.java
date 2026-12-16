package be.kdg.pro3.helpinghands.repository;

import be.kdg.pro3.helpinghands.domain.Organization;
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
public class JdbcOrganizationRepository implements OrganizationRepository {
    private static final List<Organization> organizations = new ArrayList<>();

    private final JdbcClient jdbcClient;

    public JdbcOrganizationRepository(JdbcClient jdbcClient){
        this.jdbcClient = jdbcClient;
    }

    // helper so the output is formatted from sql resultset to volunteer object
    private Organization mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Organization( rs.getString("name"),
                rs.getDate("founded_date") != null ? rs.getDate("founded_date").toLocalDate() : null,
                rs.getDouble("average_rating"),
                rs.getBoolean("is_verified"),
                rs.getString("logo_url"),
                rs.getLong("organization_id") );
    }

    @Override
    public void addOrganization(Organization organization) {
        jdbcClient.sql("""
        INSERT INTO organizations (name, founded_date, average_rating, IS_VERIFIED, LOGO_URL)
        VALUES (:name, :founded_date, :average_rating, :is_verified, :logo_url)
        """).param("name", organization.getName())
                .param("founded_date", organization.getFoundedDate())
                .param("average_rating", organization.getAverageRating())
                .param("is_verified", organization.isVerified())
                .param("logo_url", organization.getLogoUrl());
    }

    @Override
    public List<Organization> getAllOrganizations() {
        return jdbcClient.sql("""
        SELECT *
        FROM ORGANIZATIONS
        """).query(this::mapRow).list();
    }

    @Override
    public Optional<Organization> getOrganizationById(Long id){
        return jdbcClient.sql("SELECT * FROM organizations WHERE organization_id = :id")
                .param("id", id)
                .query(this::mapRow)
                .optional();
    }

    @Override
    public boolean existsById(Long id) {
        int count = jdbcClient.sql("SELECT COUNT(*) FROM organizations WHERE organization_id = :id")
                .param("id", id)
                .query(Integer.class)
                .single();
        return count > 0;
    }


    @Override // dummy
    public long nextId() {
        return organizations.stream()
                .filter(o -> o.getId() != null)
                .mapToLong(Organization::getId)
                .max()
                .orElse(0) + 1;
    }

    @Override
    public boolean deleteById(Long id) {
        int rowsAffected = jdbcClient.sql("DELETE FROM organizations WHERE ORGANIZATION_ID = :id")
                .param("id", id)
                .update();
        return rowsAffected > 0;
    }
}
