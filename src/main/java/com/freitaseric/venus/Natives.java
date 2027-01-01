package com.freitaseric.venus;

import java.util.List;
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
        define(globals, new NativeFunction("len", 1, arguments -> length(arguments.getFirst())));
        define(globals, new NativeFunction("substring", 3, Natives::substring));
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

    // Characters are code points, so that an emoji counts as one.
    private static double length(Object value) {
        if (value instanceof String text) {
            return text.codePointCount(0, text.length());
        }

        throw new NativeError("len expects a string.");
    }

    private static String substring(List<Object> arguments) {
        if (!(arguments.get(0) instanceof String text
                && arguments.get(1) instanceof Double start
                && arguments.get(2) instanceof Double end)) {
            throw new NativeError("substring expects a string and two numbers.");
        }
        if (start % 1 != 0 || end % 1 != 0 || start < 0 || start > end || end > length(text)) {
            throw new NativeError("substring positions must be whole numbers, with 0 <= start <= end <= len(text).");
        }

        int from = text.offsetByCodePoints(0, start.intValue());
        int to = text.offsetByCodePoints(0, end.intValue());
        return text.substring(from, to);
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
