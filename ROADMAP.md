# Roadmap

What comes next for Venus: native functions and a better developer experience in 0.4.x. Classes are left for 0.5.0.

## 0.4.2: fix what is scary

- [x] Say which character is unexpected: include it in the message of the `default` case in `Scanner`.
- [x] Shebang: in `Scanner`, skip the first line if the source starts with `#!`.
- [x] Endless recursion: catch the `StackOverflowError` in `visitCallExpr` and throw a `RuntimeError`.
- [x] TextMate grammar, for highlighting in IntelliJ without a plugin (needs no release).

## 0.4.3: a base for native functions

- [x] Move `clock` to its own class, which defines all native functions.
- [x] Errors in native functions: they throw an exception with only a message, and `visitCallExpr` turns it into a
  `RuntimeError` at `expr.paren`.
- [x] Show the name: `<native fn clock/0>`.
- [x] Add `type(x)`, `str(x)`, `num(text)` and `input(prompt)`.

`num` with invalid text and `input` at the end of the input return `nil`, because Venus cannot catch errors yet.

## 0.4.4: error messages

- [x] Keep the column in `Token`, computed in `Scanner`.
- [x] Show the line of code with a `^`, in syntax and runtime errors.
- [x] Show the call stack in runtime errors.
- [x] Collect syntax and resolver errors in a list, with line and column, instead of only printing them.
- [x] Let the `Resolver` run without an `Interpreter`.

This changes the error output, so the `.expected` files change with it.

## 0.4.5: editor support

- [x] Check that an LSP library, such as LSP4J, works in the native executables. LSP4J 1.0.0 works, but all its classes
  must be registered for reflection, and its two proxy interfaces too.
- [x] `venus lsp`: a language server that reports the errors of the `Scanner`, the `Parser` and the `Resolver`.
- [x] IntelliJ plugin, versioned on its own: it registers `.venus` files and starts `venus lsp`. Completion and go to
  definition come later.

## 0.4.6: REPL and more native functions

- [x] Multiple lines: if the only error is at the end of the code, the REPL shows `...` and keeps reading.
- [x] Math: `sqrt`, `floor`, `abs` and `random`.
- [x] Text: `len` and `substring`.

## 0.4.7: what was left out

- [x] Large and small numbers: print them without `E`, as in `10000000000` instead of `1.0E10`.
- [x] Arrow keys and history in the REPL, with a dependency such as JLine. Check that it works in the native
  executables first, as with LSP4J. Checked: JLine 4.7.1 with its JNI provider works in a
  macOS arm64 executable, and needs `--enable-native-access=ALL-UNNAMED` in `native-image`.
