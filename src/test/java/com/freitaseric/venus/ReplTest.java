package com.freitaseric.venus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Each .venus file is a REPL session, typed line by line.
class ReplTest {
    private static final Path CASES = Path.of("src/test/resources/repl");

    static List<String> cases() throws IOException {
        return ParserTest.namesIn(CASES);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    void answers(String name) throws Exception {
        Process process = venus(CASES.resolve(name + ".venus"));
        List<String> output = process.inputReader().readAllLines();

        assertEquals(0, process.waitFor());
        // Skip the banner and remove the prompts.
        List<String> answers = output.stream().skip(1).map(line -> line.replaceFirst("^(> |\\.\\.\\. )+", "")).filter(line -> !line.isEmpty()).toList();
        assertEquals(Files.readAllLines(CASES.resolve(name + ".expected")), answers);
    }

    @Test
    void filesStillNeedTheSemicolon(@TempDir Path directory) throws Exception {
        Path script = Files.writeString(directory.resolve("script.venus"), "1 + 2");
        Process process = venus(script, script.toString());

        assertEquals(List.of("[line 1] Error at end: Expect ';' after expression.", "1 + 2", "     ^"), process.inputReader().readAllLines());
        assertEquals(65, process.waitFor());
    }

    // A real process, because the REPL reads System.in and a script ends with System.exit.
    private static Process venus(Path input, String... args) throws IOException {
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp", System.getProperty("java.class.path"), "com.freitaseric.venus.Venus"));
        command.addAll(List.of(args));
        ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true).redirectInput(input.toFile());
        // With this variable, Java prints an extra line.
        builder.environment().remove("JAVA_TOOL_OPTIONS");
        return builder.start();
    }
}
