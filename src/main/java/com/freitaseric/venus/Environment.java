package com.freitaseric.venus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Environment {
    final Environment enclosing;
    private final Map<String, Object> globals;
    private final List<Object> locals;

    Environment() {
        this.enclosing = null;
        this.globals = new HashMap<>();
        this.locals = null;
    }

    Environment(Environment enclosing) {
        this.enclosing = enclosing;
        this.globals = null;
        this.locals = new ArrayList<>();
    }

    boolean isGlobal() {
        return enclosing == null;
    }

    void define(String name, Object value) {
        if (isGlobal()) {
            globals.put(name, value);
        } else {
            locals.add(value);
        }
    }

    void setLastLocal(Object value) {
        locals.set(locals.size() - 1, value);
    }

    Object get(Token name) {
        if (globals.containsKey(name.lexeme())) return globals.get(name.lexeme());
        throw new RuntimeError(name, "Undefined variable '" + name.lexeme() + "'.");
    }

    Object getAt(int distance, int index) {
        return ancestor(distance).locals.get(index);
    }

    void assign(Token name, Object value) {
        if (globals.containsKey(name.lexeme())) {
            globals.put(name.lexeme(), value);
            return;
        }
        throw new RuntimeError(name, "Undefined variable '" + name.lexeme() + "'.");
    }

    void assignAt(int distance, int index, Object value) {
        ancestor(distance).locals.set(index, value);
    }

    Environment ancestor(int distance) {
        Environment environment = this;
        for (int i = 0; i < distance; i++) {
            assert environment != null;
            environment = environment.enclosing;
        }

        return environment;
    }
}
