package com.freitaseric.venus;

import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Venus {
    private static final String USAGE = """
            Usage: venus [script]
                   venus lsp
            
            Without a script, starts the REPL. With lsp, starts the language server for editors.
            
            Options:
              -h, --help     Show this help
              -V, --version  Show the version""";

    private static final Interpreter interpreter = new Interpreter();
    static final List<SyntaxError> errors = new ArrayList<>();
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
                case "lsp" -> System.exit(LspServer.serve());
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
        if (!errors.isEmpty()) System.exit(65);
        if (hadRuntimeError) System.exit(70);
    }

    private static void runPrompt() throws IOException {
        IO.println("Venus " + Version.VALUE + " (Press Ctrl + C to exit)");
        // JLine needs a real terminal. With pipes, plain reading keeps the output clean.
        boolean interactive = System.console() != null && System.console().isTerminal();
        try (Terminal terminal = interactive ? TerminalBuilder.terminal() : null) {
            // Gives the arrow keys and the history. Without the option, ! and \ would be rewritten.
            LineReader reader = terminal == null ? null : LineReaderBuilder.builder()
                    .terminal(terminal)
                    .option(LineReader.Option.DISABLE_EVENT_EXPANSION, true)
                    .build();

            String source = "";
            for (; ; ) {
                String line = readLine(reader, source.isEmpty() ? "> " : "... ");
                if (line == null) break;
                // A second empty line in a row gives up on the incomplete code.
                if (line.isEmpty() && source.endsWith("\n")) {
                    source = "";
                    continue;
                }
                source = source.isEmpty() ? line : source + "\n" + line;
                errors.clear();
                if (!run(source, true)) source = "";
            }
            // The input ended in the middle of the code.
            if (!source.isEmpty()) printErrors();
        }
    }

    // Returns null when the input ends, including with Ctrl + C or Ctrl + D.
    private static String readLine(LineReader reader, String prompt) {
        if (reader == null) return IO.readln(prompt);
        try {
            return reader.readLine(prompt);
        } catch (UserInterruptException | EndOfFileException e) {
            return null;
        }
    }

    // Returns true if the REPL should read more lines, because the code is not complete yet.
    private static boolean run(String source, boolean repl) {
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();
        Parser parser = new Parser(tokens, repl);
        List<Stmt> statements = parser.parse();

        Resolver resolver = new Resolver();
        // The resolver would only add noise to the errors of a broken tree.
        if (errors.isEmpty()) resolver.resolve(statements);

        if (!errors.isEmpty()) {
            if (repl && errors.stream().allMatch(SyntaxError::incomplete)) return true;
            printErrors();
            return false;
        }

        interpreter.addLocals(resolver.locals);
        interpreter.interpret(statements);
        return false;
    }

    static void runtimeError(RuntimeError error) {
        System.err.println(error.getMessage() + "\n[line " + error.token.line() + "]");
        showSource(error.token.source(), error.token.line(), error.token.column());
        for (Frame frame : error.trace.subList(0, Math.min(error.trace.size(), 10))) {
            System.err.println("  in " + frame.function() + ", called at line " + frame.line());
        }
        if (error.trace.size() > 10) System.err.println("  ...");
        hadRuntimeError = true;
    }

    static void error(String source, int line, int column, String message) {
        errors.add(new SyntaxError(line, column, "", message, source));
    }

    static void error(Token token, String message) {
        String where = token.type() == TokenType.EOF ? " at end" : " at '" + token.lexeme() + "'";
        errors.add(new SyntaxError(token.line(), token.column(), where, message, token.source()));
    }

    static void printErrors() {
        for (SyntaxError error : errors) {
            System.err.println("[line " + error.line() + "] Error" + error.where() + ": " + error.message());
            showSource(error.source(), error.line(), error.column());
        }
    }

    // Prints the line of code and a ^ under the column.
    private static void showSource(String source, int line, int column) {
        String text = source.lines().skip(line - 1).findFirst().orElse("");
        // Tabs are kept, so that the ^ stays aligned.
        String padding = text.substring(0, column - 1).replaceAll("[^\t]", " ");
        System.err.println(text);
        System.err.println(padding + "^");
    }
}
