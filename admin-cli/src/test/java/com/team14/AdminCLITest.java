package com.team14;

import org.junit.Test;
import static org.junit.Assert.*;

public class AdminCLITest {

    @Test
    public void testTableCreationAndDeletion() {
        try {
            AdminCLI.createTable();
            AdminCLI.dropTable();
        } catch (Exception e) {
            fail("Exception during table creation/deletion: " + e.getMessage());
        }
    }
}
