#!/usr/bin/env python3
"""Generates Expr.java and Stmt.java in src/main/java/com/freitaseric/venus. Usage: ./tools/generate_ast.py"""
from pathlib import Path

OUTPUT_DIR = Path(__file__).resolve().parent.parent / "src/main/java/com/freitaseric/venus"

EXPR = {"Assign": "Token name, Expr value", "Binary": "Expr left, Token operator, Expr right",
        "Call": "Expr callee, Token paren, List<Expr> arguments", "Grouping": "Expr expression",
        "Literal": "Object value", "Logical": "Expr left, Token operator, Expr right",
        "Unary": "Token operator, Expr right", "Ternary": "Expr condition, Expr thenBranch, Expr elseBranch",
        "Variable": "Token name", "Lambda": "List<Token> params, List<Stmt> body"}
STMT = {"Block": "List<Stmt> statements", "Expression": "Expr expression", "Function": "Token name, Expr.Lambda lambda",
        "If": "Expr condition, Stmt thenBranch, Stmt elseBranch", "Print": "Expr expression",
        "Return": "Token keyword, Expr value", "Var": "Token name, Expr initializer", "Break": "Token keyword",
        "While": "Expr condition, Stmt body"}


def define_type(base, name, field_list):
    fields = field_list.split(", ")
    names = [field.split()[1] for field in fields]
    declarations = "\n".join(f"        final {field};" for field in fields)
    assignments = "\n".join(f"            this.{n} = {n};" for n in names)
    return f"""
    public static class {name} extends {base} {{
{declarations}

        {name}({field_list}) {{
{assignments}
        }}

        @Override
        <R> R accept(Visitor<R> visitor) {{
            return visitor.visit{name}{base}(this);
        }}
    }}
"""


def define_ast(base, types):
    imports = "import java.util.List;\n\n" if any("List<" in f for f in types.values()) else ""
    visits = "\n\n".join(f"        R visit{name}{base}({name} {base.lower()});" for name in types)
    classes = "".join(define_type(base, name, fields) for name, fields in types.items())
    source = f"""package com.freitaseric.venus;

{imports}abstract class {base} {{
    abstract <R> R accept(Visitor<R> visitor);

    interface Visitor<R> {{
{visits}
    }}
{classes}}}
"""
    (OUTPUT_DIR / f"{base}.java").write_text(source, encoding="utf-8")


if __name__ == "__main__":
    define_ast("Expr", EXPR)
    define_ast("Stmt", STMT)
