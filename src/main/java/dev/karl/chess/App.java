
package dev.karl.chess;

public class App {
    public static void main(String[] args) {
        var cmd = (args.length > 0) ? args[0] : "help";
        String engine = findArg(args, "--engine", "stockfish"); // assumes on PATH
        int movetime = Integer.parseInt(findArg(args, "--movetime", "1000"));
        Integer depth = hasFlag(args, "--depth") ? Integer.parseInt(findArg(args, "--depth", "15")) : null;

        try (var engineProc = new UciEngine(engine)) {
            if ("bestmove".equals(cmd)) {
                if (hasFlag(args, "--start")) {
                    var bm = engineProc.bestMoveStartPos(movetime, depth);
                    System.out.println(bm);
                } else if (hasFlag(args, "--fen")) {
                    var fen = findArg(args, "--fen", null);
                    if (fen == null) die("Missing --fen \"<FEN>\"");
                    System.out.println("fen: " + fen);
                    var bm = engineProc.bestMoveFEN(fen, movetime, depth);
                    System.out.println(bm);
                } else {
                    die("Specify --start or --fen \"<FEN>\"");
                }
            } else {
                System.out.println("Usage:\n" +
                        "  bestmove --start [--movetime ms|--depth N] --engine <path>\n" +
                        "  bestmove --fen \"<FEN>\" [--movetime ms|--depth N] --engine <path>");
            }
        }
    }

    static boolean hasFlag(String[] a, String flag) {
        for (int i = 0; i < a.length; i++) if (a[i].equals(flag)) return true;
        return false;
    }
    static String findArg(String[] a, String key, String def) {
        for (int i = 0; i < a.length - 1; i++) if (a[i].equals(key)) return a[i+1];
        return def;
    }
    static void die(String msg) { System.err.println(msg); System.exit(1); }
}
