# Changelog

All notable changes to Venus are listed here. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

## [0.4.7] - 2027-01-01

Line editing in the REPL, and numbers printed in full.

### Added

- The arrow keys edit the line in the REPL and bring back previous lines.

### Changed

- Large and small numbers print in full, such as `10000000000` instead of `1.0E10`.

## [0.4.6] - 2027-01-01

Multiple lines in the REPL, and functions for numbers and text.

### Added

- The native functions `sqrt`, `floor`, `abs`, `random`, `len` and `substring`.
- An IntelliJ IDEA plugin, versioned on its own, that colors `.venus` files and shows their errors. It is built from `editors/intellij`.

### Changed

- The REPL shows `...` and keeps reading while the code is not complete, such as inside a block. Two empty lines in a row discard the code.

## [0.4.5] - 2026-12-30

The first step of editor support: errors while you type.

### Added

- `venus lsp` starts a language server that shows the errors of a file in the editor while you type.

## [0.4.4] - 2026-12-30

Error messages that show where the error happened.

### Added

- Syntax and runtime errors show the line of code, with a `^` under the place of the error.
- Runtime errors inside functions show the calls that led to them, up to ten.

### Changed

- An error at a string that spans several lines reports the line where the string starts, not where it ends.

## [0.4.3] - 2026-12-30

Native functions to read input and convert values.

### Added

- `type(x)` returns the type of a value: `number`, `string`, `boolean`, `nil` or `function`.
- `str(x)` turns a value into the text `print` would show.
- `num(text)` turns text such as `"-2.5"` into a number, or `nil` when it is not one.
- `input(prompt)` shows the prompt and reads a line, or returns `nil` at the end of the input.

### Changed

- Printing a native function shows its name and number of parameters, as in `<native fn clock/0>`.

## [0.4.2] - 2026-12-30

Clearer errors, script files and syntax highlighting.

### Added

- A `#!` first line is ignored, so a `.venus` file can be run as a script.
- A TextMate grammar in `editors/textmate`, for syntax highlighting, with a [guide](https://github.com/freitaseric/venus-lang/blob/main/editors/README.md) to install it.

### Fixed

- The error for an unexpected character says which character it is, and an emoji is reported only once.
- Endless recursion is reported as `Stack overflow.`, with its line, instead of crashing with a Java error.

## [0.4.1] - 2026-12-29

Venus now has functions. This release includes everything from 0.4.0, which was tagged but never published.

### Added

- Functions with `fun`, `return` and closures.
- Anonymous functions, as in `fun (a) { return a; }`.
- Function calls and the first native function, `clock`.
- `venus.jar`, which runs on any system with Java 25 or newer.

### Changed

- **Breaking:** in a block or function, it is an error to declare a variable twice or to read it in its own initializer.
- **Breaking:** it is an error to declare a local variable or function that is never used.
- Local variables are faster: they are looked up by position instead of by name.

## [0.3.0] - 2026-12-28

Venus now has control flow.

### Added

- `if` and `else`.
- `while` and `for` loops, with `break`.
- The logical operators `and` and `or`.

### Fixed

- Strings keep line breaks and backslashes as written.
- The x64 executables also run on older CPUs, without AVX2.

## [0.2.0] - 2026-12-27

Venus now runs real programs, with statements, variables and scopes.

### Added

- `print`, `var`, assignment and `{ }` blocks.
- The REPL shows the value of an expression typed without `;`.
- An executable for Intel Macs.

### Changed

- **Breaking:** in files, statements need a `;`, and only `print` shows a value.
- All syntax errors in a file are reported at once.

### Fixed

- The executable for Apple silicon also runs on macOS 15. The one in 0.1.1 needs macOS 26.

## [0.1.1] - 2026-12-27

Venus now ships as a native executable, with no Java required.

### Added

- Executables for macOS (arm64), Linux (x64 and arm64) and Windows (x64).
- The `--version` and `--help` options.

### Fixed

- Unknown options and unreadable files show a clear error.

## [0.1.0] - 2026-12-27

First release of Venus. It evaluates a single expression, from a file or in the REPL.

### Added

- Numbers, strings, booleans and `nil`, with arithmetic and comparisons.
- The `?:` ternary, the comma operator and unary `+`.
- `//` and `/* */` comments.
- Syntax and runtime errors with the line number.

[Unreleased]: https://github.com/freitaseric/venus-lang/compare/v0.4.7...HEAD
[0.4.7]: https://github.com/freitaseric/venus-lang/compare/v0.4.6...v0.4.7
[0.4.6]: https://github.com/freitaseric/venus-lang/compare/v0.4.5...v0.4.6
[0.4.5]: https://github.com/freitaseric/venus-lang/compare/v0.4.4...v0.4.5
[0.4.4]: https://github.com/freitaseric/venus-lang/compare/v0.4.3...v0.4.4
[0.4.3]: https://github.com/freitaseric/venus-lang/compare/v0.4.2...v0.4.3
[0.4.2]: https://github.com/freitaseric/venus-lang/compare/v0.4.1...v0.4.2
[0.4.1]: https://github.com/freitaseric/venus-lang/compare/v0.3.0...v0.4.1
[0.3.0]: https://github.com/freitaseric/venus-lang/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/freitaseric/venus-lang/compare/v0.1.1...v0.2.0
[0.1.1]: https://github.com/freitaseric/venus-lang/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/freitaseric/venus-lang/commits/v0.1.0
