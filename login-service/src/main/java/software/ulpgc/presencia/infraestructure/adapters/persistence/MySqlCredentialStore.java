package software.ulpgc.presencia.infraestructure.adapters.persistence;

import software.ulpgc.presencia.application.ports.persistence.CredentialStore;

import java.sql.*;
import java.util.Optional;

public class MySqlCredentialStore implements CredentialStore {

    private static final String SELECT_PASSWORD_HASH = "SELECT password_hash FROM credentials WHERE user_id = ?";

    private final PreparedStatement byPersonId;

    private MySqlCredentialStore(Connection connection) throws SQLException {
        this.byPersonId = connection.prepareStatement(SELECT_PASSWORD_HASH);
    }

    public static MySqlCredentialStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlCredentialStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized Optional<String> passwordHashOf(String personId) {
        try {
            byPersonId.setString(1, personId);
            try (ResultSet resultSet = byPersonId.executeQuery()) {
                return !resultSet.next() ? Optional.empty() : Optional.of(resultSet.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
