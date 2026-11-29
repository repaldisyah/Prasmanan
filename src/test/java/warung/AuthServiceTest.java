package warung;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import warung.model.User;
import warung.service.AuthService;
import warung.util.Database;

class AuthServiceTest {
    @Test
    void memeriksaAkunDemoDariDatabase() throws Exception {
        Database database = new Database(
                "jdbc:sqlite:file:auth-" + UUID.randomUUID() + "?mode=memory&cache=shared");
        try (java.sql.Connection keepAlive = database.connect()) {
            database.initialize();
            AuthService authService = new AuthService(database);

            User admin = authService.autentikasi("admin", "admin123".toCharArray());
            assertEquals("ADMIN", admin.getRole());
            assertNull(authService.autentikasi("admin", "salah".toCharArray()));
        }
    }
}
