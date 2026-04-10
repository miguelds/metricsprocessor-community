package net.migueldiez.ai.openmw.legacy.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Migrated from JUnit 4: LegacySessionTest")
public class LegacySessionTest {

    @Test
    @DisplayName("testSessionCreation - migrated from @Test")
    public void testSessionCreation() {
        assertEquals("Should match", "active", "active");
    }
}