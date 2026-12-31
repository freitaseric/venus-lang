package com.freitaseric.venus;

record SyntaxError(int line, int column, String where, String message, String source) {
}
