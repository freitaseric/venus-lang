package com.freitaseric.venus;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

class Resolver implements Expr.Visitor<Object>, Stmt.Visitor<Void> {
    // How many scopes up each local variable is, and its position there. Read by the interpreter.
    final Map<Expr, Slot> locals = new HashMap<>();
    private final Stack<Map<String, Local>> scopes = new Stack<>();
    private FunctionType currentFunction = FunctionType.NONE;
    private int loopDepth = 0;

    void resolve(List<Stmt> statements) {
        for (Stmt statement : statements) {
            resolve(statement);
        }
    }

    @Override
    public Void visitBlockStmt(Stmt.Block stmt) {
        beginScope();
        resolve(stmt.statements);
        endScope();
        return null;
    }

    @Override
    public Void visitVarStmt(Stmt.Var stmt) {
        declare(stmt.name);
        if (stmt.initializer != null) {
            resolve(stmt.initializer);
        }
        define(stmt.name);
        return null;
    }

    @Override
    public Object visitVariableExpr(Expr.Variable expr) {
        if (!scopes.isEmpty()) {
            Local current = scopes.peek().get(expr.name.lexeme());
            if (current != null && !current.defined) {
                Venus.error(expr.name, "Can't read local variable in its own initializer.");
            }
        }
        Local local = resolveLocal(expr, expr.name);
        if (local != null) local.used = true;
        return null;
    }

    @Override
    public Object visitAssignExpr(Expr.Assign expr) {
        resolve(expr.value);
        resolveLocal(expr, expr.name);
        return null;
    }

    @Override
    public Void visitFunctionStmt(Stmt.Function stmt) {
        declare(stmt.name);
        define(stmt.name);

        resolveLambda(stmt.lambda);
        return null;
    }

    @Override
    public Object visitLambdaExpr(Expr.Lambda expr) {
        resolveLambda(expr);
        return null;
    }

    @Override
    public Void visitExpressionStmt(Stmt.Expression stmt) {
        resolve(stmt.expression);
        return null;
    }

    @Override
    public Void visitIfStmt(Stmt.If stmt) {
        resolve(stmt.condition);
        resolve(stmt.thenBranch);
        if (stmt.elseBranch != null) resolve(stmt.elseBranch);
        return null;
    }

    @Override
    public Void visitPrintStmt(Stmt.Print stmt) {
        resolve(stmt.expression);
        return null;
    }

    @Override
    public Void visitReturnStmt(Stmt.Return stmt) {
        if (currentFunction == FunctionType.NONE) {
            Venus.error(stmt.keyword, "Can't use 'return' outside of a function.");
        }

        if (stmt.value != null) {
            resolve(stmt.value);
        }

        return null;
    }

    @Override
    public Void visitWhileStmt(Stmt.While stmt) {
        resolve(stmt.condition);
        loopDepth++;
        resolve(stmt.body);
        loopDepth--;
        return null;
    }

    @Override
    public Void visitBreakStmt(Stmt.Break stmt) {
        if (loopDepth < 1) Venus.error(stmt.keyword, "Can't use 'break' outside of a loop.");
        return null;
    }

    @Override
    public Void visitBinaryExpr(Expr.Binary expr) {
        resolve(expr.left);
        resolve(expr.right);
        return null;
    }

    @Override
    public Void visitCallExpr(Expr.Call expr) {
        resolve(expr.callee);

        for (Expr argument : expr.arguments) {
            resolve(argument);
        }

        return null;
    }

    @Override
    public Void visitGroupingExpr(Expr.Grouping expr) {
        resolve(expr.expression);
        return null;
    }

    @Override
    public Void visitLiteralExpr(Expr.Literal expr) {
        return null;
    }

    @Override
    public Void visitLogicalExpr(Expr.Logical expr) {
        resolve(expr.left);
        resolve(expr.right);
        return null;
    }

    @Override
    public Void visitTernaryExpr(Expr.Ternary expr) {
        resolve(expr.condition);
        resolve(expr.thenBranch);
        resolve(expr.elseBranch);
        return null;
    }

    @Override
    public Void visitUnaryExpr(Expr.Unary expr) {
        resolve(expr.right);
        return null;
    }

    private void resolve(Stmt stmt) {
        stmt.accept(this);
    }

    private void resolve(Expr expr) {
        expr.accept(this);
    }

    private Local resolveLocal(Expr expr, Token name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            Local local = scopes.get(i).get(name.lexeme());
            if (local != null) {
                locals.put(expr, new Slot(scopes.size() - 1 - i, local.index));
                return local;
            }
        }
        return null;
    }

    private void resolveLambda(Expr.Lambda lambda) {
        FunctionType enclosingFunction = currentFunction;
        int enclosingLoopDepth = loopDepth;
        currentFunction = FunctionType.FUNCTION;
        loopDepth = 0;

        beginScope();
        for (Token param : lambda.params) {
            declare(param);
            define(param);
            // The caller decides how many arguments to pass, so a function may not need all of them.
            scopes.peek().get(param.lexeme()).used = true;
        }
        resolve(lambda.body);
        endScope();

        currentFunction = enclosingFunction;
        loopDepth = enclosingLoopDepth;
    }

    private void beginScope() {
        scopes.push(new LinkedHashMap<>());
    }

    private void endScope() {
        for (Local local : scopes.pop().values()) {
            if (!local.used) Venus.error(local.name, "Local variable is never used.");
        }
    }

    private void declare(Token name) {
        if (scopes.isEmpty()) return;

        Map<String, Local> scope = scopes.peek();
        if (scope.containsKey(name.lexeme())) {
            Venus.error(name, "Already a variable with this name in this scope.");
        }

        // The interpreter defines the variables of a scope in this same order.
        scope.put(name.lexeme(), new Local(name, scope.size()));
    }

    private void define(Token name) {
        if (scopes.isEmpty()) return;
        scopes.peek().get(name.lexeme()).defined = true;
    }

    record Slot(int distance, int index) {
    }

    private enum FunctionType {NONE, FUNCTION}

    private static class Local {
        final Token name;
        final int index;
        boolean defined = false;
        boolean used = false;

        Local(Token name, int index) {
            this.name = name;
            this.index = index;
        }
    }
}
