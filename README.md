<h1 align="center">
  <img src="assets/logo-wordmark.svg" alt="Venus" width="420">
</h1>

Venus is a work-in-progress programming language written in Java. It is my study project for the book
[_Crafting Interpreters_](https://craftinginterpreters.com/) by Robert Nystrom, and it starts from the Lox language.

```c
// example.venus
1 + 2 * 3 == 7 ? "yes" : "no"
```

For now, Venus reads an expression and prints its syntax tree (AST):

```text
(?: (== (+ 1.0 (* 2.0 3.0)) 7.0) yes no)
```

> [!NOTE]
> Venus does not run code yet: `1 + 2` prints `(+ 1.0 2.0)`, not `3`.

## Usage

You need JDK 25 or newer. Clone the repository and build it:

```bash
git clone https://github.com/freitaseric/venus-lang.git
cd venus-lang
./gradlew classes
```

Start the REPL (`Ctrl+D` to exit):

```bash
java -cp build/classes/java/main com.freitaseric.venus.Venus
```

Or run a file:

```bash
java -cp build/classes/java/main com.freitaseric.venus.Venus example.venus
```

## Status

- [x] Scanner, with `//` and `/* */` comments
- [x] Expression parser
- [x] AST printing
- [ ] Expression evaluation
- [ ] Variables and statements
- [ ] Control flow
- [ ] Functions
- [ ] Classes

Beyond the book's Lox, the parser accepts the comma operator, the `?:` ternary and unary `+`. It also reports a missing
left-hand operand, as in `* 2`.

## Grammar

From lowest to highest precedence:

```text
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

Run the tests:

```bash
./gradlew test
```

Each test case is a pair of files in `src/test/resources`: the code in `.venus` and the expected output in `.expected`.

The AST classes in `Expr.java` are generated. To change them, edit `tools/generate_ast.py` and run:

```bash
python3 tools/generate_ast.py
```

## License

[MIT](LICENSE). Part of the code comes from the book _Crafting Interpreters_ by Robert Nystrom, also under MIT.
