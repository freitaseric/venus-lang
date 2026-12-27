package com.freitaseric.venus;

class RuntimeError extends RuntimeException {
    final Token token;

    RuntimeError(Token token, String message) {
        this.token = token;
        super(message);
    }
}
