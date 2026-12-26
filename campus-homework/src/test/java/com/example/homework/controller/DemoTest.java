package com.example.homework.controller;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DemoTest {
    @Test void scoreBoundaries() {
        ScoreBands bands = new ScoreBands();
        for (int value : new int[]{-1, 0, 59, 60, 69, 70, 79, 80, 89, 90, 100, 101}) bands.add(value);
        assertArrayEquals(new Integer[]{2,2,2,2,2}, bands.rows().values().toArray());
    }

    @Test void displayNames() {
        assertEquals("报告.pdf", StoredUpload.displayName("folder/报告.pdf"));
        assertEquals("task.txt", StoredUpload.displayName("folder\\task.txt"));
        assertEquals("attachment", StoredUpload.displayName(null));
    }

    @Test void passwordRoundTrip() {
        String hash = DemoPasswords.hash("test only");
        assertTrue(DemoPasswords.matches("test only", hash));
        assertFalse(DemoPasswords.matches("wrong", hash));
    }
}
