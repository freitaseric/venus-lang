package com.freitaseric.venus;

import java.util.ArrayList;
import java.util.List;

class RuntimeError extends RuntimeException {
    final Token token;
    final List<Frame> trace = new ArrayList<>();

    RuntimeError(Token token, String message) {
        this.token = token;
        super(message);
    }
}
