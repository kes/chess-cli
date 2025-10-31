
# chess-cli

A tiny, clean **Java CLI** that talks to **Stockfish** (UCI engine). Set a position (start or FEN) and get the engine's **best move**.

> Works with Java 21+. Requires a Stockfish binary on your machine.

---

## ✨ Features
- `bestmove --start` — best move from initial position
- `bestmove --fen "<FEN>"` — best move from any position
- Time or depth controls: `--movetime 1000` or `--depth 15`
- Clean, testable UCI wrapper (`UciEngine`), isolated process I/O
- JUnit 5 tests

---

## 🚀 Quick Start

1. **Install Java 21+**  
   Confirm with: `java -version`

2. **Get Stockfish**  
   - macOS: `brew install stockfish`  
   - Linux: use your package manager or download a binary from the official site  
   - Windows: download the `.exe` and note its path

3. **Clone and build**
   ```bash
   git clone <your-fork-url> chess-cli
   cd chess-cli
   # If you have Gradle installed, generate a wrapper then use it:
   gradle wrapper
   ./gradlew build
   ```

4. **Run examples**
   ```bash
   # Start position (1 second thinking time)
   ./gradlew run --args='bestmove --start --movetime 1000 --engine stockfish'

   # From a FEN (depth search)
   ./gradlew run --args='bestmove --fen "r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 2 4" --depth 15 --engine stockfish'
   ```

> If `stockfish` isn't on your PATH, pass the full path to `--engine`.

---

## 🧪 Tests
Run tests with a system property pointing to your engine (or ensure `stockfish` is on PATH):

```bash
./gradlew test -Dengine=stockfish
```

---

## 📦 Packaging
Create a runnable JAR:
```bash
./gradlew jar
# then
java -jar build/libs/chess-cli-0.1.0.jar bestmove --start --movetime 1000 --engine stockfish
```

---

## 📄 License Notes
This app is licensed under MIT (see LICENSE.md). 

---

## 🛣️ Next Steps
- Parse evaluation and PV lines
- Add `perft` and legal move checks
- JavaFX or web UI board to visualize moves
- PGN step-through + analysis

## 🤖 AI
Initial project scaffolding generated with the assistance of ChatGPT (GPT-5), then refined, tested, and documented by Karl Stump.
