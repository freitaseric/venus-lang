package com.freitaseric.venus;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// A real process, because the server owns System.in, System.out and the exit code.
class LspTest {
    @Test
    void reportsErrorsAsTheFileChanges() throws Exception {
        ProcessBuilder builder = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), "com.freitaseric.venus.Venus", "lsp");
        builder.environment().remove("JAVA_TOOL_OPTIONS");
        Process process = builder.redirectError(ProcessBuilder.Redirect.DISCARD).start();

        try (OutputStream input = process.getOutputStream()) {
            send(input, """
                    {"jsonrpc":"2.0","id":1,"method":"initialize","params":{"capabilities":{}}}""");
            send(input, """
                    {"jsonrpc":"2.0","method":"textDocument/didOpen","params":{"textDocument":{"uri":"file:///a.venus","languageId":"venus","version":1,"text":"var a = 1;\\nprint a +;\\n"}}}""");
            send(input, """
                    {"jsonrpc":"2.0","method":"textDocument/didChange","params":{"textDocument":{"uri":"file:///a.venus","version":2},"contentChanges":[{"text":"return;"}]}}""");
            send(input, """
                    {"jsonrpc":"2.0","method":"textDocument/didChange","params":{"textDocument":{"uri":"file:///a.venus","version":3},"contentChanges":[{"text":"print 1;"}]}}""");
            send(input, """
                    {"jsonrpc":"2.0","id":2,"method":"shutdown"}""");
            send(input, """
                    {"jsonrpc":"2.0","method":"exit"}""");
        }

        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(process.waitFor(30, TimeUnit.SECONDS));
        assertEquals(0, process.exitValue());

        String[] published = output.split("textDocument/publishDiagnostics");
        assertEquals(4, published.length, output);
        assertTrue(published[1].contains("\"start\":{\"line\":1,\"character\":9}"), output);
        assertTrue(published[1].contains("Expect expression."), output);
        assertTrue(published[2].contains("outside of a function."), output);
        assertTrue(published[3].contains("\"diagnostics\":[]"), output);
    }

    private static void send(OutputStream input, String message) throws IOException {
        byte[] body = message.getBytes(StandardCharsets.UTF_8);
        input.write(("Content-Length: " + body.length + "\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
        input.write(body);
        input.flush();
    }
}
