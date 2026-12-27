package com.freitaseric.venus;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterpreterTest {
    private static final Path CASES = Path.of("src/test/resources/interpreter");
    private static final Path ERROR_CASES = Path.of("src/test/resources/runtime_errors");

    static List<String> cases() throws IOException {
        return ParserTest.namesIn(CASES);
    }

    static List<String> errorCases() throws IOException {
        return ParserTest.namesIn(ERROR_CASES);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    void evaluates(String name) throws IOException {
        Output output = run(CASES, name);

        assertEquals(expected(CASES, name), output.out());
        assertEquals(List.of(), output.err());
        assertFalse(Venus.hadRuntimeError);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorCases")
    void reportsRuntimeErrors(String name) throws IOException {
        Output output = run(ERROR_CASES, name);

        assertEquals(expected(ERROR_CASES, name), output.err());
        assertEquals(List.of(), output.out());
        assertTrue(Venus.hadRuntimeError);
    }

    // Lists of lines, so that Windows line endings do not matter.
    private record Output(List<String> out, List<String> err) {
    }

    private static List<String> expected(Path directory, String name) throws IOException {
        return Files.readAllLines(directory.resolve(name + ".expected"));
    }

    private static Output run(Path directory, String name) throws IOException {
        // Clean errors before start
        Venus.hadError = false;
        Venus.hadRuntimeError = false;

        String source = Files.readString(directory.resolve(name + ".venus"));
        List<Stmt> statements = new Parser(new Scanner(source).scanTokens()).parse();
        assertFalse(Venus.hadError);

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true));
        System.setErr(new PrintStream(err, true));
        try {
            new Interpreter().interpret(statements);
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        return new Output(out.toString().lines().toList(), err.toString().lines().toList());
    }
}
