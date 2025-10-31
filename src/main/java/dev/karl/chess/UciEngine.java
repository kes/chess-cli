
package dev.karl.chess;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public final class UciEngine implements AutoCloseable {
    private final Process process;
    private final BufferedWriter stdin;
    private final BufferedReader stdout;

    public UciEngine(String enginePath) {
        try {
            this.process = new ProcessBuilder(enginePath)
                    .redirectErrorStream(true)
                    .start();
            this.stdin = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
            this.stdout = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));

            send("uci");
            await(line -> line.startsWith("uciok"), 5, TimeUnit.SECONDS);
            send("isready");
            await(line -> line.startsWith("readyok"), 5, TimeUnit.SECONDS);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to start engine", e);
        }
    }

    public void setOption(String name, String value) {
        send("setoption name " + name + " value " + value);
    }

    public String bestMoveStartPos(int movetimeMs, Integer depth) {
        send("ucinewgame");
        send("position startpos");
        return goAndReadBestMove(movetimeMs, depth);
    }

    public String bestMoveFEN(String fen, int movetimeMs, Integer depth) {
        send("ucinewgame");
        send("position fen " + fen);
        return goAndReadBestMove(movetimeMs, depth);
    }

    private String goAndReadBestMove(int movetimeMs, Integer depth) {
        if (depth != null) {
            send("go depth " + depth);
        } else {
            send("go movetime " + movetimeMs);
        }
        String best = awaitAndExtractBestMove(30, TimeUnit.SECONDS);
        // keep engine synchronized
        send("isready");
        await(line -> line.startsWith("readyok"), 5, TimeUnit.SECONDS);
        return best;
    }

    private void send(String cmd) {
        try {
            stdin.write(cmd);
            stdin.write("\n");
            stdin.flush();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to send to engine: " + cmd, e);
        }
    }

    private void await(Predicate<String> done, long timeout, TimeUnit unit) {
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        String line;
        try {
            while (System.nanoTime() < deadline && (line = stdout.readLine()) != null) {
                if (done.test(line)) return;
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        throw new RuntimeException("Timed out waiting for engine response");
    }

    private String awaitAndExtractBestMove(long timeout, TimeUnit unit) {
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        String best = null;
        String line;
        try {
            while (System.nanoTime() < deadline && (line = stdout.readLine()) != null) {
                if (line.startsWith("bestmove ")) {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 2) best = parts[1];
                    break;
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (best == null) throw new RuntimeException("No bestmove received");
        return best;
    }

    @Override public void close() {
        try {
            send("quit");
        } catch (Exception ignored) {}
        process.destroy();
    }
}
