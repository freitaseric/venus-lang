# Roadmap

What comes next for Venus: native functions and a better developer experience in 0.4.x. Classes are left for 0.5.0.

## 0.4.2: fix what is scary

- [x] Say which character is unexpected: include it in the message of the `default` case in `Scanner`.
- [x] Shebang: in `Scanner`, skip the first line if the source starts with `#!`.
- [ ] Endless recursion: count the depth in `visitCallExpr` and throw a `RuntimeError` past a limit, instead of a Java
  `StackOverflowError`.
- [ ] TextMate grammar, for highlighting in IntelliJ without a plugin (needs no release).

## 0.4.3: a base for native functions

- [ ] Move `clock` to its own class, which defines all native functions.
- [ ] Errors in native functions: they throw an exception with only a message, and `visitCallExpr` turns it into a
  `RuntimeError` at `expr.paren`.
- [ ] Show the name: `<native fn clock>`.
- [ ] Add `type(x)`, `str(x)`, `num(text)` and `input()`.

`num` with invalid text and `input` at the end of the input return `nil`, because Venus cannot catch errors yet.

## 0.4.4: error messages

- [ ] Keep the column in `Token`, computed in `Scanner`.
- [ ] Show the line of code with a `^`, in syntax and runtime errors.
- [ ] Show the call stack in runtime errors.
- [ ] Collect syntax and resolver errors in a list, with line and column, instead of only printing them.
- [ ] Let the `Resolver` run without an `Interpreter`.

This changes the error output, so the `.expected` files change with it.

## 0.4.5: editor support

- [ ] Check that an LSP library, such as LSP4J, works in the native executables.
- [ ] `venus lsp`: a language server that reports the errors of the `Scanner`, the `Parser` and the `Resolver`.
- [ ] IntelliJ plugin, versioned on its own: it registers `.venus` files and starts `venus lsp`. Completion and go to
  definition come later.

## 0.4.6: REPL and more native functions

- [ ] Multiple lines: if the only error is at the end of the code, the REPL shows `...` and keeps reading.
- [ ] Math: `sqrt`, `floor`, `abs` and `random`.
- [ ] Text: `len` and `substring`.

## Not planned

- Arrow keys and history in the REPL: they need a dependency such as JLine, and `rlwrap venus` already works.
- Large numbers print as `1.0E10`: cosmetic, and can go in any version.
