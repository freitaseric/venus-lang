package com.freitaseric.venus;

import java.util.List;

interface VenusCallable {
    int arity();
    Object call(Interpreter interpreter, List<Object> arguments);
}
