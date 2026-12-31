package com.freitaseric.venus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.freitaseric.venus.TokenType.*;
import static java.lang.Character.isDigit;

public class Scanner {
    private static final Map<String, TokenType> keywords;

    static {
        keywords = new HashMap<>();
        keywords.put("and", AND);
        keywords.put("class", CLASS);
        keywords.put("else", ELSE);
        keywords.put("false", FALSE);
        keywords.put("for", FOR);
        keywords.put("fun", FUN);
        keywords.put("if", IF);
        keywords.put("nil", NIL);
        keywords.put("or", OR);
        keywords.put("print", PRINT);
        keywords.put("return", RETURN);
        keywords.put("super", SUPER);
        keywords.put("this", THIS);
        keywords.put("true", TRUE);
        keywords.put("var", VAR);
        keywords.put("while", WHILE);
        keywords.put("break", BREAK);
    }

    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private int line = 1;
    private int start = 0;
    private int current = 0;
    // Index of the first character of the current line.
    private int lineStart = 0;
    // Where the token being scanned begins.
    private int startLine = 1;
    private int startColumn = 1;

    Scanner(String source) {
        this.source = source;
    }

    List<Token> scanTokens() {
        if (source.startsWith("#!")) {
            while (peek() != '\n' && !isAtEnd()) advance();
        }

        while (!isAtEnd()) {
            start = current;
            startLine = line;
            startColumn = column(start);
            scanToken();
        }

        addEof();
        return tokens;
    }

    // Placed after the last visible character, so that "at end" errors do not point at an empty line.
    private void addEof() {
        String code = source.stripTrailing();
        int lastLine = (int) code.chars().filter(c -> c == '\n').count() + 1;
        int column = code.length() - code.lastIndexOf('\n');
        tokens.add(new Token(EOF, "", null, lastLine, column, source));
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }

    // Call right after consuming a '\n'.
    private void newLine() {
        line++;
        lineStart = current;
    }

    // Columns start at 1.
    private int column(int index) {
        return index - lineStart + 1;
    }

    private void scanToken() {
        char c = advance();
        switch (c) {
            case '(':
                addToken(LEFT_PAREN);
                break;
            case ')':
                addToken(RIGHT_PAREN);
                break;
            case '{':
                addToken(LEFT_BRACE);
                break;
            case '}':
                addToken(RIGHT_BRACE);
                break;
            case ',':
                addToken(COMMA);
                break;
            case '.':
                addToken(DOT);
                break;
            case '-':
                addToken(MINUS);
                break;
            case '+':
                addToken(PLUS);
                break;
            case ';':
                addToken(SEMICOLON);
                break;
            case '*':
                addToken(STAR);
                break;
            case '?':
                addToken(QUESTION);
                break;
            case ':':
                addToken(COLON);
                break;
            case '!':
                addToken(match('=') ? BANG_EQUAL : BANG);
                break;
            case '=':
                addToken(match('=') ? EQUAL_EQUAL : EQUAL);
                break;
            case '<':
                addToken(match('=') ? LESS_EQUAL : LESS);
                break;
            case '>':
                addToken(match('=') ? GREATER_EQUAL : GREATER);
                break;
            case '/':
                if (match('/')) {
                    while (peek() != '\n' && !isAtEnd()) advance();
                } else if (match('*')) {
                    blockComment();
                } else {
                    addToken(SLASH);
                }
                break;
            case ' ':
            case '\r':
            case '\t':
                break;
            case '\n':
                newLine();
                break;
            case '"':
                string();
                break;

            default:
                if (isDigit(c)) {
                    number();
                } else if (isAlpha(c)) {
                    identifier();
                } else {
                    int codePoint = source.codePointAt(start);
                    current = start + Character.charCount(codePoint);
                    error("Unexpected character '" + Character.toString(codePoint) + "'.");
                }
                break;
        }
    }

    private void string() {
        while (peek() != '"' && !isAtEnd()) {
            if (advance() == '\n') newLine();
        }

        if (isAtEnd()) {
            error("Unterminated string literal.");
            return;
        }

        advance();

        addToken(STRING, source.substring(start + 1, current - 1));
    }

    private void number() {
        while (isDigit(peek())) advance();

        if (peek() == '.' && isDigit(peekNext())) {

            do advance(); while (isDigit(peek()));
        }

        addToken(NUMBER, Double.parseDouble(source.substring(start, current)));
    }

    private void identifier() {
        while (isAlphaNumeric(peek())) advance();

        String text = source.substring(start, current);
        TokenType type = keywords.get(text);
        if (type == null) type = IDENTIFIER;

        addToken(type);
    }

    private void blockComment() {
        while (!(peek() == '*' && peekNext() == '/') && !isAtEnd()) {
            if (advance() == '\n') newLine();
        }

        if (isAtEnd()) {
            error("Unterminated block comment.");
            return;
        }

        // Consume the "*/".
        advance();
        advance();
    }

    private char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(current);
    }

    private char peekNext() {
        if (current + 1 >= source.length()) return '\0';
        return source.charAt(current + 1);
    }

    private boolean match(char expected) {
        if (isAtEnd()) return false;
        if (source.charAt(current) != expected) return false;

        current++;
        return true;
    }

    private char advance() {
        return source.charAt(current++);
    }

    private void addToken(TokenType type) {
        addToken(type, null);
    }

    private void addToken(TokenType type, Object literal) {
        String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, startLine, startColumn, source));
    }

    // Reports where the token being scanned begins.
    private void error(String message) {
        Venus.error(source, startLine, startColumn, message);
    }

    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c == '_');
    }

    private boolean isAlphaNumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }
}
