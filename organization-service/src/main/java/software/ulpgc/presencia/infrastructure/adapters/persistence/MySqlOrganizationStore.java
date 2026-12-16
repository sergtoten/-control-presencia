package software.ulpgc.presencia.infrastructure.adapters.persistence;

import software.ulpgc.presencia.application.model.Organization;
import software.ulpgc.presencia.application.ports.persistence.OrganizationStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

public class MySqlOrganizationStore implements OrganizationStore {

    private static final int DUPLICATE_ENTRY = 1062;
    private static final String INSERT_ORGANIZATION =
            "INSERT INTO organizations (id, name, created_by, created_at) VALUES (?, ?, ?, ?)";
    private static final String FIND_ORGANIZATION =
            "SELECT id, name, created_by, created_at FROM organizations WHERE id = ?";

    private final PreparedStatement insert;
    private final PreparedStatement find;

    private MySqlOrganizationStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(INSERT_ORGANIZATION);
        this.find = connection.prepareStatement(FIND_ORGANIZATION);
    }

    public static MySqlOrganizationStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlOrganizationStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized boolean save(Organization organization) {
        try {
            insertOrganization(organization);
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICATE_ENTRY) return false;
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Organization> findById(String organizationId) {
        try {
            find.setString(1, organizationId);
            try (ResultSet resultSet = find.executeQuery()) {
                return resultSet.next() ? Optional.of(toOrganization(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void insertOrganization(Organization organization) throws SQLException {
        insert.setString(1, organization.organizationId());
        insert.setString(2, organization.name());
        insert.setString(3, organization.createdBy());
        insert.setTimestamp(4, Timestamp.from(organization.createdAt()));
        insert.executeUpdate();
    }

    private Organization toOrganization(ResultSet resultSet) throws SQLException {
        return new Organization(
                resultSet.getString(1),
                resultSet.getString(2),
                resultSet.getString(3),
                resultSet.getTimestamp(4).toInstant()
        );
    }
}