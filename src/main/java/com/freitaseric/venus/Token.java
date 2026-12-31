package com.freitaseric.venus;

record Token(TokenType type, String lexeme, Object literal, int line, int column, String source) {

    @Override
    public String toString() {
        return type + " " + lexeme + " " + literal;
    }
}
