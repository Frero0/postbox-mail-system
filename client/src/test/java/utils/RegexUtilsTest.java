package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegexUtilsTest {
    @Test
    void validatesExpectedEmailFormats() {
        assertTrue(RegexUtils.validateEmail("alice@postbox.local"));
        assertTrue(RegexUtils.validateEmail("first.last+tag@example.com"));
        assertFalse(RegexUtils.validateEmail("missing-at-sign"));
        assertFalse(RegexUtils.validateEmail(null));
    }
}
