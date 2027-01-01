<h1 align="center">
  <img src="assets/logo-wordmark.svg" alt="Venus" width="420">
</h1>

[![Release](https://img.shields.io/github/v/release/freitaseric/venus-lang?include_prereleases)](https://github.com/freitaseric/venus-lang/releases)

Venus is a work-in-progress programming language written in Java. It is my study project for the book
[_Crafting Interpreters_](https://craftinginterpreters.com/) by Robert Nystrom, and it starts from the Lox language.

```c
// example.venus
var answer = 1 + 2 * 3;
{
  var answer = "local";
  print answer;
}
print answer == 7 ? "yes" : "no";
```

This program prints:

```text
local
yes
```

> [!NOTE]
> Venus has no classes yet.

## Installation

### macOS

Apple silicon:

```bash
sudo mkdir -p /usr/local/bin
curl -fsSL https://github.com/freitaseric/venus-lang/releases/latest/download/venus-macos-arm64.tar.gz | sudo tar --no-same-owner -xz -C /usr/local/bin venus
```

Intel:

```bash
sudo mkdir -p /usr/local/bin
curl -fsSL https://github.com/freitaseric/venus-lang/releases/latest/download/venus-macos-x64.tar.gz | sudo tar --no-same-owner -xz -C /usr/local/bin venus
```

> [!NOTE]
> The macOS executables are not signed by Apple, so macOS blocks them if you download them with a browser. The commands
> above avoid that.

### Linux

You need glibc 2.34 or newer (Ubuntu 22.04, Debian 12, Fedora 35) and zlib. Alpine is not supported.

x64:

```bash
curl -fsSL https://github.com/freitaseric/venus-lang/releases/latest/download/venus-linux-x64.tar.gz | sudo tar --no-same-owner -xz -C /usr/local/bin venus
```

arm64:

```bash
curl -fsSL https://github.com/freitaseric/venus-lang/releases/latest/download/venus-linux-arm64.tar.gz | sudo tar --no-same-owner -xz -C /usr/local/bin venus
```

### Windows (x64)

In PowerShell, on Windows 10 or newer:

```powershell
curl.exe -fsSLO https://github.com/freitaseric/venus-lang/releases/latest/download/venus-windows-x64.tar.gz
tar -xzf venus-windows-x64.tar.gz -C "$env:LOCALAPPDATA\Microsoft\WindowsApps" venus.exe
```

## Usage

Start the REPL (`Ctrl+C` to exit):

```bash
venus
```

In a terminal, the arrow keys edit the line and go back to the previous ones.

Type an expression without `;` to see its value:

```text
> 1 + 2
3
```

While the code is not complete, such as inside a block, the REPL shows `...` and keeps reading. Two empty
lines in a row discard the code:

```text
> fun double(n) {
...   return n * 2;
... }
> double(4)
8
```

Or run a file:

```bash
venus example.venus
```

A file whose first line starts with `#!` can run as a script. On macOS and Linux, start it with
`#!/usr/bin/env venus` and make it executable with `chmod +x example.venus`.

Use `--help` to see the options and `--version` to see the version.

## Editor support

`venus lsp` starts a language server, which talks over standard input and output. Editors that support the
[Language Server Protocol](https://microsoft.github.io/language-server-protocol/) can run it to show syntax errors,
and errors such as an unused local variable, while you type. For IntelliJ IDEA, there is a
[plugin](editors/README.md#intellij-idea-plugin).

## Native functions

| Function        | Returns                                                                         |
|-----------------|---------------------------------------------------------------------------------|
| `clock()`       | The seconds since 1 January 1970.                                               |
| `type(x)`       | The type of `x`: `"number"`, `"string"`, `"boolean"`, `"nil"` or `"function"`.  |
| `str(x)`        | `x` as the text `print` would show.                                             |
| `num(text)`     | The number in `text`, such as `"-2.5"`, or `nil` when it is not one.            |
| `input(prompt)` | A line typed after `prompt`, or `nil` at the end of the input.                  |
| `sqrt(x)`       | The square root of `x`, or `NaN` when `x` is negative.                          |
| `floor(x)`      | The largest whole number that is not greater than `x`.                          |
| `abs(x)`        | `x` without its sign.                                                           |
| `random()`      | A number from 0 up to, but not including, 1.                                    |
| `len(text)`     | The number of characters in `text`.                                             |
| `substring(text, start, end)` | The characters from position `start`, the first being 0, up to `end`, not included. |

## Syntax highlighting

There is a TextMate grammar in `editors/textmate`. See [how to install it in your editor](editors/README.md).

## Status

- [x] Scanner, with `//` and `/* */` comments
- [x] Expression parser
- [x] AST printing
- [x] Expression evaluation, with runtime errors
- [x] `print` and expression statements
- [x] Variables, assignment and block scopes
- [x] Control flow
- [x] Functions
- [ ] Classes

Beyond the book's Lox, Venus has `break`, the comma operator, the `?:` ternary, unary `+` and anonymous functions, as in
`fun (a) { return a; }`. It also reports a missing left-hand operand, as in `* 2`, and local variables that are
never used.

## Grammar

Expressions go from lowest to highest precedence:

```text
program     → declaration* EOF ;
declaration → funDecl | varDecl | statement ;
funDecl     → "fun" function ;
function    → IDENTIFIER lambda ;
lambda      → "(" parameters? ")" block ;
parameters  → IDENTIFIER ( "," IDENTIFIER )* ;
varDecl     → "var" IDENTIFIER ( "=" expression )? ";" ;
statement   → forStmt | ifStmt | printStmt | returnStmt | whileStmt | breakStmt | block | exprStmt ;
forStmt     → "for" "(" ( varDecl | exprStmt | ";" ) expression? ";" expression? ")" statement ;
ifStmt      → "if" "(" expression ")" statement ( "else" statement )? ;
whileStmt   → "while" "(" expression ")" statement ;
breakStmt   → "break" ";" ;
block       → "{" declaration* "}" ;
printStmt   → "print" expression ";" ;
returnStmt  → "return" expression? ";" ;
exprStmt    → expression ";" ;
expression  → comma ;
comma       → assignment ( "," assignment )* ;
assignment  → IDENTIFIER "=" assignment | conditional ;
conditional → or ( "?" expression ":" conditional )? ;
or          → and ( "or" and )* ;
and         → equality ( "and" equality )* ;
equality    → comparison ( ( "!=" | "==" ) comparison )* ;
comparison  → term ( ( ">" | ">=" | "<" | "<=" ) term )* ;
term        → factor ( ( "-" | "+" ) factor )* ;
factor      → unary ( ( "/" | "*" ) unary )* ;
unary       → ( "!" | "-" | "+" ) unary | call ;
call        → primary ( "(" arguments? ")" )* ;
arguments   → assignment ( "," assignment )* ;
primary     → NUMBER | STRING | IDENTIFIER | "true" | "false" | "nil" | "(" expression ")" | "fun" lambda ;
```

## Development

You need JDK 25 or newer. Clone the repository and start the REPL:

```bash
git clone https://github.com/freitaseric/venus-lang.git
cd venus-lang
./gradlew -q --console=plain run
```

Or run a file:

```bash
./gradlew -q --console=plain run --args="example.venus"
```

To run Venus without Gradle, build the jar. It goes to `build/libs`, with the version in its name:

```bash
./gradlew jar
java -jar build/libs/Venus-*.jar example.venus
```

Run the tests:

```bash
./gradlew test
```

Each test case is a pair of files in `src/test/resources`: the code in `.venus` and the expected output in `.expected`.

The AST classes in `Expr.java` and `Stmt.java` are generated. To change them, edit `tools/generate_ast.py` and run:

```bash
python3 tools/generate_ast.py
```

The changes of each version are in [CHANGELOG.md](CHANGELOG.md). To publish a release, follow [RELEASE.md](RELEASE.md).

## License

[MIT](LICENSE). Part of the code comes from the book _Crafting Interpreters_ by Robert Nystrom, also under MIT.
