package com.freitaseric.venus;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScannerTest {
    @Test
    void errorsAreCollectedWithLineAndColumn() {
        Venus.errors.clear();
        new Scanner("var a;\n  @ #").scanTokens();

        assertEquals(List.of("2:3", "2:5"),
                Venus.errors.stream().map(error -> error.line() + ":" + error.column()).toList());
        Venus.errors.clear();
    }

    @Test
    void tokensKnowWhereTheyStart() {
        String source = """
                #!/usr/bin/env venus
                var a = "x
                y"; print a;
                /* one
                two */ a;\ta;""";

        List<String> positions = new Scanner(source).scanTokens().stream()
                .map(token -> token.lexeme() + " " + token.line() + ":" + token.column())
                .toList();

        assertEquals(List.of("var 2:1", "a 2:5", "= 2:7", "\"x\ny\" 2:9", "; 3:3", "print 3:5", "a 3:11", "; 3:12",
                "a 5:8", "; 5:9", "a 5:11", "; 5:12", " 5:13"), positions);
    }
}
