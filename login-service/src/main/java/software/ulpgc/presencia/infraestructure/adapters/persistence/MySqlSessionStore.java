package software.ulpgc.presencia.infraestructure.adapters.persistence;

import software.ulpgc.presencia.application.model.Session;
import software.ulpgc.presencia.application.ports.persistence.SessionStore;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.HexFormat;
import java.util.Optional;

public class MySqlSessionStore implements SessionStore {

    private final PreparedStatement insert;
    private final PreparedStatement find;
    private final PreparedStatement delete;

    private static final String ADD_SESSION = "INSERT INTO sessions (token, user_id, created_at, expires_at) VALUES (?, ?, ?, ?)";
    private static final String FIND_SESSION = "SELECT user_id, created_at, expires_at FROM sessions WHERE token = ?";
    private static final String DELETE_SESSION = "DELETE FROM sessions WHERE token = ?";

    private MySqlSessionStore(Connection connection) throws SQLException {
        this.insert = connection.prepareStatement(ADD_SESSION);
        this.delete = connection.prepareStatement(DELETE_SESSION);
        this.find = connection.prepareStatement(FIND_SESSION);
    }

    public static MySqlSessionStore createWith(String url, String dbUser, String dbPassword) throws SQLException {
        return new MySqlSessionStore(DriverManager.getConnection(url, dbUser, dbPassword));
    }

    @Override
    public synchronized void save(Session session) {
        try {
            insertSession(session);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Optional<Session> find(String token) {
        try {
            find.setString(1, hash(token));
            try (ResultSet resultSet = find.executeQuery()) {
                return !resultSet.next() ? Optional.empty() : Optional.of(toSession(token, resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized void delete(String token) {
        try {
            deleteSession(token);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Session toSession(String token, ResultSet resultSet) throws SQLException {
        return new Session(
                token,
                resultSet.getString(1),
                resultSet.getTimestamp(2).toInstant(),
                resultSet.getTimestamp(3).toInstant()
        );
    }

    private void deleteSession(String token) throws SQLException {
        delete.setString(1, hash(token));
        delete.executeUpdate();
    }

    private void insertSession(Session session) throws SQLException {
        insert.setString(1, hash(session.token()));
        insert.setString(2, session.personId());
        insert.setTimestamp(3, Timestamp.from(session.createdAt()));
        insert.setTimestamp(4, Timestamp.from(session.expiresAt()));
        insert.executeUpdate();
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
