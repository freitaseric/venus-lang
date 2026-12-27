package com.freitaseric.venus;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VenusTest {
    @Test
    void printsTheProjectVersion() throws IOException {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
        try {
            Venus.main(new String[]{"--version"});
        } finally {
            System.setOut(originalOut);
        }

        assertEquals("Venus " + System.getProperty("venus.version"), captured.toString().strip());
    }
}
