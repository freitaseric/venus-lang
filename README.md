<h1 align="center">
  <img src="assets/logo-wordmark.svg" alt="Venus" width="420">
</h1>

[![Release](https://img.shields.io/github/v/release/freitaseric/venus-lang?include_prereleases)](https://github.com/freitaseric/venus-lang/releases)

Venus is a work-in-progress programming language written in Java. It is my study project for the book
[_Crafting Interpreters_](https://craftinginterpreters.com/) by Robert Nystrom, and it starts from the Lox language.

```c
// example.venus
print 1 + 2 * 3 == 7 ? "yes" : "no";
```

For now, Venus runs a list of statements. This program prints:

```text
yes
```

> [!NOTE]
> Venus has no variables yet. Statements need a `;` at the end, also in the REPL, and only `print` shows a value.

## Installation

### macOS (Apple silicon)

```bash
sudo mkdir -p /usr/local/bin
curl -fsSL https://github.com/freitaseric/venus-lang/releases/latest/download/venus-macos-arm64.tar.gz | sudo tar --no-same-owner -xz -C /usr/local/bin venus
```

> [!NOTE]
> The macOS executable is not signed by Apple, so macOS blocks it if you download it with a browser. The command above
> avoids that.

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

Or run a file:

```bash
venus example.venus
```

Use `--help` to see the options and `--version` to see the version.

## Status

- [x] Scanner, with `//` and `/* */` comments
- [x] Expression parser
- [x] AST printing
- [x] Expression evaluation, with runtime errors
- [x] `print` and expression statements
- [ ] Variables
- [ ] Control flow
- [ ] Functions
- [ ] Classes

Beyond the book's Lox, the parser accepts the comma operator, the `?:` ternary and unary `+`. It also reports a missing
left-hand operand, as in `* 2`.

## Grammar

Expressions go from lowest to highest precedence:

```text
program     → statement* EOF ;
statement   → printStmt | exprStmt ;
printStmt   → "print" expression ";" ;
exprStmt    → expression ";" ;
expression  → comma ;
comma       → conditional ( "," conditional )* ;
conditional → equality ( "?" expression ":" conditional )? ;
equality    → comparison ( ( "!=" | "==" ) comparison )* ;
comparison  → term ( ( ">" | ">=" | "<" | "<=" ) term )* ;
term        → factor ( ( "-" | "+" ) factor )* ;
factor      → unary ( ( "/" | "*" ) unary )* ;
unary       → ( "!" | "-" | "+" ) unary | primary ;
primary     → NUMBER | STRING | "true" | "false" | "nil" | "(" expression ")" ;
```

## Development

You need JDK 25 or newer. Clone the repository, build it and start the REPL:

```bash
git clone https://github.com/freitaseric/venus-lang.git
cd venus-lang
./gradlew classes
java -cp build/classes/java/main com.freitaseric.venus.Venus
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

To publish a release, set the version in `build.gradle.kts`, commit, and push a tag such as `v0.2.0`. GitHub Actions
builds an executable for each platform and attaches them to the release.

## License

[MIT](LICENSE). Part of the code comes from the book _Crafting Interpreters_ by Robert Nystrom, also under MIT.
