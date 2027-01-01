package com.freitaseric.venus;

import java.util.function.DoubleUnaryOperator;

final class Natives {
    static void defineAll(Environment globals) {
        define(globals, new NativeFunction("clock", 0, _ -> (double) System.currentTimeMillis() / 1000.0));
        define(globals, new NativeFunction("type", 1, arguments -> typeName(arguments.getFirst())));
        define(globals, new NativeFunction("str", 1, arguments -> Interpreter.stringify(arguments.getFirst())));
        define(globals, new NativeFunction("num", 1, arguments -> parseNumber(arguments.getFirst())));
        define(globals, new NativeFunction("input", 1, arguments -> {
            if (arguments.getFirst() instanceof String prompt) {
                return IO.readln(prompt);
            }

            throw new NativeError("prompt must be a string.");
        }));
        define(globals, math("sqrt", Math::sqrt));
        define(globals, math("floor", Math::floor));
        define(globals, math("abs", Math::abs));
        define(globals, new NativeFunction("random", 0, _ -> Math.random()));
    }

    private static void define(Environment globals, NativeFunction function) {
        globals.define(function.name(), function);
    }

    private static NativeFunction math(String name, DoubleUnaryOperator operator) {
        return new NativeFunction(name, 1, arguments -> {
            if (arguments.getFirst() instanceof Double number) {
                return operator.applyAsDouble(number);
            }

            throw new NativeError(name + " expects a number.");
        });
    }

    private static String typeName(Object value) {
        return switch (value) {
            case null -> "nil";
            case Double ignored -> "number";
            case String ignored -> "string";
            case Boolean ignored -> "boolean";
            default -> "function";
        };
    }

    private static Object parseNumber(Object value) {
        if (!(value instanceof String text)) {
            throw new NativeError("num expects a string.");
        }
        if (!text.matches("-?\\d+(\\.\\d+)?")) {
            return null;
        }

        return Double.parseDouble(text);
    }
}
