package com.freitaseric.venus;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ParserTest {
    private static final Path CASES = Path.of("src/test/resources/parser");
    private static final Path ERROR_CASES = Path.of("src/test/resources/parser_errors");

    static List<String> cases() throws IOException {
        return namesIn(CASES);
    }

    static List<String> errorCases() throws IOException {
        return namesIn(ERROR_CASES);
    }

    static List<String> namesIn(Path directory) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.map(f -> f.getFileName().toString()).filter(f -> f.endsWith(".venus")).map(f -> f.replace(".venus", "")).sorted().toList();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    void parses(String name) throws IOException {
        // Clean errors before start
        Venus.errors.clear();

        String source = Files.readString(CASES.resolve(name + ".venus"));
        List<String> expected = Files.readAllLines(CASES.resolve(name + ".expected"));

        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();
        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();

        assertEquals(List.of(), Venus.errors);
        assertEquals(expected, statements.stream().map(new AstPrinter()::print).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorCases")
    void reportsErrors(String name) throws IOException {
        String source = Files.readString(ERROR_CASES.resolve(name + ".venus"));
        String expected = Files.readString(ERROR_CASES.resolve(name + ".expected")).strip();

        assertEquals(expected, errorsFrom(() -> new Parser(new Scanner(source).scanTokens()).parse()));
    }

    static String errorsFrom(Runnable code) {
        PrintStream originalErr = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setErr(new PrintStream(captured, true));
        Venus.errors.clear();
        try {
            code.run();
            Venus.printErrors();
        } finally {
            System.setErr(originalErr);
        }

        // Only the messages matter here, not the line numbers.
        return captured.toString().replaceAll("(?m)^\\[line \\d+] ", "").strip();
    }
}
