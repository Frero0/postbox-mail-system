package dataAccess;

import model.Session;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionDataAccessTest {
    @Test
    void loadsTheDemoAddressDirectory() {
        new SessionDataAccess().loadAvailableEmail();

        assertTrue(Session.getInstance().getAvailableMailAddress().contains("alice@postbox.local"));
        assertTrue(Session.getInstance().getAvailableMailAddress().contains("federico@postbox.local"));
    }
}
