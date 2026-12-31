package com.freitaseric.venus;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Venus {
    private static final String USAGE = """
            Usage: venus [script]
            
            Without a script, starts the REPL.
            
            Options:
              -h, --help     Show this help
              -V, --version  Show the version""";

    private static final Interpreter interpreter = new Interpreter();
    static boolean hadError = false;
    static boolean hadRuntimeError = false;

    static void main(String[] args) throws IOException {
        if (args.length > 1) {
            usageError("Expected at most one argument.");
        } else if (args.length == 0) {
            runPrompt();
        } else {
            switch (args[0]) {
                case "-h", "--help" -> IO.println(USAGE);
                case "-V", "--version" -> IO.println("Venus " + Version.VALUE);
                case String arg when arg.startsWith("-") -> usageError("Unknown option '" + arg + "'.");
                default -> runFile(args[0]);
            }
        }
    }

    private static void usageError(String message) {
        System.err.println(message + "\n\n" + USAGE);
        System.exit(64);
    }

    private static void runFile(String path) {
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(Paths.get(path));
        } catch (IOException e) {
            System.err.println("Cannot read file '" + path + "'.");
            System.exit(66);
            return;
        }
        run(new String(bytes, Charset.defaultCharset()), false);
        if (hadError) System.exit(65);
        if (hadRuntimeError) System.exit(70);
    }

    private static void runPrompt() throws IOException {
        IO.println("Venus " + Version.VALUE + " (Press Ctrl + C to exit)");
        for (; ; ) {
            String line = IO.readln("> ");
            if (line == null) break;
            run(line, true);
            hadError = false;
        }
    }

    private static void run(String source, boolean repl) {
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();
        Parser parser = new Parser(tokens, repl);
        List<Stmt> statements = parser.parse();

        if (hadError) return;

        Resolver resolver = new Resolver(interpreter);
        resolver.resolve(statements);

        if (hadError) return;

        interpreter.interpret(statements);
    }

    static void runtimeError(RuntimeError error) {
        System.err.println(error.getMessage() + "\n[line " + error.token.line() + "]");
        showSource(error.token.source(), error.token.line(), error.token.column());
        hadRuntimeError = true;
    }

    static void error(String source, int line, int column, String message) {
        report(line, "", message);
        showSource(source, line, column);
    }

    static void error(Token token, String message) {
        if (token.type() == TokenType.EOF) {
            report(token.line(), " at end", message);
        } else {
            report(token.line(), " at '" + token.lexeme() + "'", message);
        }
        showSource(token.source(), token.line(), token.column());
    }

    // Prints the line of code and a ^ under the column.
    private static void showSource(String source, int line, int column) {
        String text = source.lines().skip(line - 1).findFirst().orElse("");
        // Tabs are kept, so that the ^ stays aligned.
        String padding = text.substring(0, column - 1).replaceAll("[^\t]", " ");
        System.err.println(text);
        System.err.println(padding + "^");
    }

    private static void report(int line, String where, String message) {
        System.err.println("[line " + line + "] Error" + where + ": " + message);
        hadError = true;
    }
}
