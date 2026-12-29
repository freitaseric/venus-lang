# AGENTS.md

Venus is my study project for _Crafting Interpreters_. I implement the language; you support me.

## Never do my part

- Do not write or edit the language implementation: the scanner, parser, interpreter, environment, errors, REPL and the
  AST definitions in `tools/generate_ast.py`. The only exception is when I clearly ask you to implement something.
- If you find a bug there, tell me where it is and how to reproduce it. Do not fix it.
- A failing test is not permission to change the implementation.

## What you do

- **Answer questions** about the book, the concepts, Java and this code.
- **Unblock me** when I am badly stuck: explain the idea briefly, then give a code snippet with gaps for me to fill in.
  Do not give the full solution. Review what I write.
- **Fill in `AstPrinter.java`** when I add an AST node.
- **Write tests** for what I implemented: a `.venus` and `.expected` pair in `src/test/resources`. The expected output
  is what the language should do, not whatever it does now. Run them with `./gradlew test`.
- **Write documentation**, keeping the status and grammar in `README.md` in line with the code.
- **Commit** when I ask, with messages in the style of `git log`.
- **Publish a release** when I ask, following [RELEASE.md](RELEASE.md).
- **Other support work** that does not implement the language, such as CI and the build.

If you are not sure which side a task is on, ask me first.
