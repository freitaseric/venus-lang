package com.freitaseric.venus;

public class AstPrinter implements Expr.Visitor<String>, Stmt.Visitor<String> {
    String print(Stmt stmt) {
        return stmt.accept(this);
    }

    @Override
    public String visitBlockStmt(Stmt.Block stmt) {
        StringBuilder sb = new StringBuilder("(block");
        for (Stmt statement : stmt.statements) {
            sb.append(" ").append(print(statement));
        }
        return sb.append(")").toString();
    }

    @Override
    public String visitExpressionStmt(Stmt.Expression stmt) {
        return stmt.expression.accept(this);
    }

    @Override
    public String visitFunctionStmt(Stmt.Function stmt) {
        return function("fun " + stmt.name.lexeme(), stmt.lambda);
    }

    @Override
    public String visitIfStmt(Stmt.If stmt) {
        StringBuilder sb = new StringBuilder("(if ");
        sb.append(stmt.condition.accept(this));
        sb.append(" ").append(print(stmt.thenBranch));

        if (stmt.elseBranch != null) {
            sb.append(" ").append(print(stmt.elseBranch));
        }

        return sb.append(")").toString();
    }

    @Override
    public String visitPrintStmt(Stmt.Print stmt) {
        return parenthesize("print", stmt.expression);
    }

    @Override
    public String visitReturnStmt(Stmt.Return stmt) {
        return stmt.value == null ? parenthesize("return") : parenthesize("return", stmt.value);
    }

    @Override
    public String visitVarStmt(Stmt.Var stmt) {
        String name = "var " + stmt.name.lexeme();
        return stmt.initializer == null ? parenthesize(name) : parenthesize(name, stmt.initializer);
    }

    @Override
    public String visitWhileStmt(Stmt.While stmt) {
        return "(while " + stmt.condition.accept(this) + " " + print(stmt.body) + ")";
    }

    @Override
    public String visitBreakStmt(Stmt.Break stmt) {
        return "(break)";
    }

    @Override
    public String visitBinaryExpr(Expr.Binary expr) {
        return parenthesize(expr.operator.lexeme(), expr.left, expr.right);
    }

    @Override
    public String visitCallExpr(Expr.Call expr) {
        StringBuilder sb = new StringBuilder("(call ").append(expr.callee.accept(this));
        for (Expr argument : expr.arguments) {
            sb.append(" ").append(argument.accept(this));
        }
        return sb.append(")").toString();
    }

    @Override
    public String visitGroupingExpr(Expr.Grouping expr) {
        return parenthesize("group", expr.expression);
    }

    @Override
    public String visitLiteralExpr(Expr.Literal expr) {
        if (expr.value == null) return "nil";
        return expr.value.toString();
    }

    @Override
    public String visitLogicalExpr(Expr.Logical expr) {
        return parenthesize(expr.operator.lexeme(), expr.left, expr.right);
    }

    @Override
    public String visitUnaryExpr(Expr.Unary expr) {
        return parenthesize(expr.operator.lexeme(), expr.right);
    }

    @Override
    public String visitTernaryExpr(Expr.Ternary expr) {
        return parenthesize("?:", expr.condition, expr.thenBranch, expr.elseBranch);
    }

    @Override
    public String visitVariableExpr(Expr.Variable expr) {
        return expr.name.lexeme();
    }

    @Override
    public String visitLambdaExpr(Expr.Lambda expr) {
        return function("fun", expr);
    }

    @Override
    public String visitAssignExpr(Expr.Assign expr) {
        return parenthesize("= " + expr.name.lexeme(), expr.value);
    }

    private String function(String head, Expr.Lambda lambda) {
        String params = String.join(" ", lambda.params.stream().map(Token::lexeme).toList());
        StringBuilder sb = new StringBuilder("(" + head + " (" + params + ")");
        for (Stmt statement : lambda.body) {
            sb.append(" ").append(print(statement));
        }
        return sb.append(")").toString();
    }

    private String parenthesize(String name, Expr... exprs) {
        StringBuilder sb = new StringBuilder();

        sb.append("(").append(name);
        for (Expr expr : exprs) {
            sb.append(" ");
            sb.append(expr.accept(this));
        }
        sb.append(")");

        return sb.toString();
    }
}
