package software.ulpgc.presencia.infraestructure.adapters.persistence;

import software.ulpgc.presencia.application.ports.persistence.UserDirectory;

import java.sql.*;
import java.util.Optional;

public class MySqlUserDirectory implements UserDirectory {

    private static final String SELECT_ID_BY_IDENTIFIER = "SELECT id FROM users WHERE dni = ? OR email = ?";

    private final PreparedStatement byIdentifier;

    private MySqlUserDirectory(Connection connection) throws SQLException {
        this.byIdentifier = connection.prepareStatement(SELECT_ID_BY_IDENTIFIER);
    }

    public static MySqlUserDirectory createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlUserDirectory(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized Optional<String> personIdOf(String identifier) {
        try {
            byIdentifier.setString(1, identifier);
            byIdentifier.setString(2, identifier);
            try (ResultSet resultSet = byIdentifier.executeQuery()) {
                if (!resultSet.next()) return Optional.empty();
                return Optional.of(resultSet.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
