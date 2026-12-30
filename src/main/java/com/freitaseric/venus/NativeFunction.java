package com.freitaseric.venus;

import java.util.List;
import java.util.function.Function;

record NativeFunction(String name, int arity, Function<List<Object>, Object> body) implements VenusCallable {
    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        return body.apply(arguments);
    }

    @Override
    public String toString() {
        return "<native fn " + name + "/" + arity + ">";
    }
}
