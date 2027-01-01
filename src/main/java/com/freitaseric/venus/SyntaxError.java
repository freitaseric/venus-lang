package com.freitaseric.venus;

record SyntaxError(int line, int column, String where, String message, String source) {
    // More code could fix it.
    boolean incomplete() {
        return where.equals(" at end") || message.startsWith("Unterminated ");
    }
}
