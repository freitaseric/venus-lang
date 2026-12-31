package com.freitaseric.venus;

import org.junit.jupiter.api.Test;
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
        Output output = run(new Interpreter(), source(CASES, name));

        assertEquals(expected(CASES, name), output.out());
        assertEquals(List.of(), output.err());
        assertFalse(Venus.hadRuntimeError);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorCases")
    void reportsRuntimeErrors(String name) throws IOException {
        Output output = run(new Interpreter(), source(ERROR_CASES, name));

        assertEquals(expected(ERROR_CASES, name), output.err());
        assertEquals(List.of(), output.out());
        assertTrue(Venus.hadRuntimeError);
    }

    // The REPL keeps using the same interpreter after an error.
    @Test
    void leavesTheBlockScopeAfterARuntimeError() {
        Interpreter interpreter = new Interpreter();
        run(interpreter, "var a = 1; { var a = 2; a; -nil; }");

        assertEquals(List.of("1"), run(interpreter, "print a;").out());
    }

    // Lists of lines, so that Windows line endings do not matter.
    private record Output(List<String> out, List<String> err) {
    }

    private static List<String> expected(Path directory, String name) throws IOException {
        return Files.readAllLines(directory.resolve(name + ".expected"));
    }

    private static String source(Path directory, String name) throws IOException {
        return Files.readString(directory.resolve(name + ".venus"));
    }

    private static Output run(Interpreter interpreter, String source) {
        // Clean errors before start
        Venus.errors.clear();
        Venus.hadRuntimeError = false;

        List<Stmt> statements = new Parser(new Scanner(source).scanTokens()).parse();
        Resolver resolver = new Resolver();
        resolver.resolve(statements);
        interpreter.addLocals(resolver.locals);
        assertEquals(List.of(), Venus.errors);

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true));
        System.setErr(new PrintStream(err, true));
        try {
            interpreter.interpret(statements);
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        return new Output(out.toString().lines().toList(), err.toString().lines().toList());
    }
}
