package warung.service;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Base64;
import warung.model.User;
import warung.util.Database;

public final class AuthService {
    private final Database database;

    public AuthService(Database database) {
        this.database = database;
    }

    public User autentikasi(String username, char[] password) throws SQLException {
        String sql = "SELECT id_user, username, password_hash, nama, role "
                + "FROM user WHERE username = ?";
        try (Connection connection = database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                String passwordHash = result.getString("password_hash");
                if (!cocok(password, passwordHash)) {
                    return null;
                }
                return new User(
                        result.getInt("id_user"),
                        result.getString("username"),
                        passwordHash,
                        result.getString("nama"),
                        result.getString("role"));
            }
        }
    }

    private boolean cocok(char[] password, String storedHash) {
        String[] parts = storedHash.split(":", -1);
        if (parts.length != 2) {
            throw new IllegalStateException("Format hash password di database tidak valid.");
        }

        byte[] salt;
        byte[] expectedHash;
        try {
            salt = Base64.getDecoder().decode(parts[0]);
            expectedHash = Base64.getDecoder().decode(parts[1]);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Hash password di database tidak valid.", exception);
        }

        ByteBuffer encodedPassword = StandardCharsets.UTF_8.encode(CharBuffer.wrap(password));
        byte[] passwordBytes = new byte[encodedPassword.remaining()];
        encodedPassword.get(passwordBytes);
        byte[] input = new byte[salt.length + passwordBytes.length];
        System.arraycopy(salt, 0, input, 0, salt.length);
        System.arraycopy(passwordBytes, 0, input, salt.length, passwordBytes.length);

        try {
            byte[] actualHash = MessageDigest.getInstance("SHA-256").digest(input);
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 tidak tersedia pada Java Runtime.", exception);
        } finally {
            Arrays.fill(passwordBytes, (byte) 0);
            Arrays.fill(input, (byte) 0);
        }
    }
}
