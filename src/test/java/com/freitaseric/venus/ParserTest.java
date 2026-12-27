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

    // An expression statement prints as its expression, and "print 1;" as "(print 1.0)".
    private static final Stmt.Visitor<String> PRINTER = new Stmt.Visitor<>() {
        @Override
        public String visitExpressionStmt(Stmt.Expression stmt) {
            return new AstPrinter().print(stmt.expression);
        }

        @Override
        public String visitPrintStmt(Stmt.Print stmt) {
            return "(print " + new AstPrinter().print(stmt.expression) + ")";
        }
    };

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
        Venus.hadError = false;

        String source = Files.readString(CASES.resolve(name + ".venus"));
        List<String> expected = Files.readAllLines(CASES.resolve(name + ".expected"));

        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();
        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();

        assertFalse(Venus.hadError);
        assertEquals(expected, statements.stream().map(stmt -> stmt.accept(PRINTER)).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorCases")
    void reportsErrors(String name) throws IOException {
        String source = Files.readString(ERROR_CASES.resolve(name + ".venus"));
        String expected = Files.readString(ERROR_CASES.resolve(name + ".expected")).strip();

        PrintStream originalErr = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setErr(new PrintStream(captured, true));
        try {
            new Parser(new Scanner(source).scanTokens()).parse();
        } finally {
            System.setErr(originalErr);
        }

        // Only the messages matter here, not the line numbers.
        String actual = captured.toString().replaceAll("(?m)^\\[line \\d+] ", "").strip();
        assertEquals(expected, actual);
    }
}
