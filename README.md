<h1 align="center">
  <img src="assets/logo-wordmark.svg" alt="Venus" width="420">
</h1>

Venus é uma linguagem de programação em construção, escrita em Java. É meu projeto de estudo do livro
[_Crafting Interpreters_](https://craftinginterpreters.com/), de Robert Nystrom, e parte da linguagem Lox.

```c
// exemplo.venus
1 + 2 * 3 == 7 ? "sim" : "não"
```

Por enquanto, o Venus lê uma expressão e mostra a árvore sintática (AST) dela:

```text
(?: (== (+ 1.0 (* 2.0 3.0)) 7.0) sim não)
```

> [!NOTE]
> O Venus ainda não executa código: `1 + 2` mostra `(+ 1.0 2.0)`, não `3`.

## Como usar

Você precisa do JDK 25 ou mais recente. Clone o repositório e compile:

```bash
git clone https://github.com/freitaseric/venus-lang.git
cd venus-lang
./gradlew classes
```

Abra o REPL (`Ctrl+D` para sair):

```bash
java -cp build/classes/java/main com.freitaseric.venus.Venus
```

Ou passe um arquivo:

```bash
java -cp build/classes/java/main com.freitaseric.venus.Venus exemplo.venus
```

## O que já funciona

- [x] Scanner, com comentários `//` e `/* */`
- [x] Parser de expressões
- [x] Impressão da AST
- [ ] Avaliação de expressões
- [ ] Variáveis e comandos
- [ ] Controle de fluxo
- [ ] Funções
- [ ] Classes

Além do Lox do livro, o parser aceita o operador vírgula, o ternário `?:` e o `+` unário. Ele também avisa quando
falta o operando à esquerda, como em `* 2`.

## Gramática

Da menor para a maior precedência:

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

## Desenvolvimento

Rode os testes:

```bash
./gradlew test
```

Cada caso de teste é um par de arquivos em `src/test/resources`: o código em `.venus` e a saída esperada em `.expected`.

As classes da AST em `Expr.java` são geradas. Para mudá-las, edite `tools/generate_ast.py` e rode:

```bash
python3 tools/generate_ast.py
```

## Licença

[MIT](LICENSE). Parte do código vem do livro _Crafting Interpreters_, de Robert Nystrom, também sob MIT.
