package com.freitaseric.venus;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ResolverTest {
    private static final Path ERROR_CASES = Path.of("src/test/resources/resolver_errors");

    static List<String> errorCases() throws IOException {
        return ParserTest.namesIn(ERROR_CASES);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorCases")
    void reportsErrors(String name) throws IOException {
        // Clean errors before start
        Venus.hadError = false;

        String source = Files.readString(ERROR_CASES.resolve(name + ".venus"));
        String expected = Files.readString(ERROR_CASES.resolve(name + ".expected")).strip();

        List<Stmt> statements = new Parser(new Scanner(source).scanTokens()).parse();
        assertFalse(Venus.hadError);

        assertEquals(expected, ParserTest.errorsFrom(() -> new Resolver(new Interpreter()).resolve(statements)));
    }
}
