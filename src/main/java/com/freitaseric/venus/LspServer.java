package com.freitaseric.venus;

import org.eclipse.lsp4j.*;
import org.eclipse.lsp4j.launch.LSPLauncher;
import org.eclipse.lsp4j.services.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

// `venus lsp`: talks to an editor over standard input and output, and reports the errors of the open files.
// Nothing here may print to standard output, which belongs to the protocol.
public final class LspServer implements LanguageServer, TextDocumentService, WorkspaceService {
    private LanguageClient client;
    private boolean shutdownRequested = false;

    // Returns the exit code, once the editor closes the input.
    static int serve() {
        LspServer server = new LspServer();
        var launcher = LSPLauncher.createServerLauncher(server, System.in, System.out);
        server.client = launcher.getRemoteProxy();
        try {
            launcher.startListening().get();
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("The language server stopped: " + e.getMessage());
            return 1;
        }
        return server.shutdownRequested ? 0 : 1;
    }

    static List<Diagnostic> diagnose(String source) {
        Venus.errors.clear();
        try {
            List<Stmt> statements = new Parser(new Scanner(source).scanTokens()).parse();
            // The resolver would only add noise to the errors of a broken tree.
            if (Venus.errors.isEmpty()) new Resolver().resolve(statements);
        } catch (StackOverflowError e) {
            return List.of(diagnostic(0, 0, "The code is nested too deeply to check."));
        }

        List<Diagnostic> diagnostics = Venus.errors.stream()
                .map(error -> diagnostic(error.line() - 1, error.column() - 1, error.message()))
                .toList();
        Venus.errors.clear();
        return diagnostics;
    }

    // Lines and characters start at 0 in the protocol.
    private static Diagnostic diagnostic(int line, int character, String message) {
        Range range = new Range(new Position(line, character), new Position(line, character + 1));
        return new Diagnostic(range, message, DiagnosticSeverity.Error, "venus");
    }

    private void publish(String uri, List<Diagnostic> diagnostics) {
        client.publishDiagnostics(new PublishDiagnosticsParams(uri, diagnostics));
    }

    @Override
    public CompletableFuture<InitializeResult> initialize(InitializeParams params) {
        ServerCapabilities capabilities = new ServerCapabilities();
        // The editor sends the whole text on every change.
        capabilities.setTextDocumentSync(TextDocumentSyncKind.Full);
        return CompletableFuture.completedFuture(new InitializeResult(capabilities, new ServerInfo("venus", Version.VALUE)));
    }

    @Override
    public void didOpen(DidOpenTextDocumentParams params) {
        publish(params.getTextDocument().getUri(), diagnose(params.getTextDocument().getText()));
    }

    @Override
    public void didChange(DidChangeTextDocumentParams params) {
        publish(params.getTextDocument().getUri(), diagnose(params.getContentChanges().getLast().getText()));
    }

    @Override
    public void didClose(DidCloseTextDocumentParams params) {
        publish(params.getTextDocument().getUri(), List.of());
    }

    @Override
    public void didSave(DidSaveTextDocumentParams params) {
    }

    @Override
    public void didChangeConfiguration(DidChangeConfigurationParams params) {
    }

    @Override
    public void didChangeWatchedFiles(DidChangeWatchedFilesParams params) {
    }

    @Override
    public CompletableFuture<Object> shutdown() {
        shutdownRequested = true;
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public void exit() {
        System.exit(shutdownRequested ? 0 : 1);
    }

    @Override
    public TextDocumentService getTextDocumentService() {
        return this;
    }

    @Override
    public WorkspaceService getWorkspaceService() {
        return this;
    }
}
