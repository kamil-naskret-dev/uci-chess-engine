# uci-chess-engine

A chess engine written in plain Java (no build tools, no external dependencies), speaking the [UCI (Universal Chess Interface)](https://en.wikipedia.org/wiki/Universal_Chess_Interface) protocol over stdin/stdout. The engine plugs straight into any UCI-compatible GUI (e.g. [Arena Chess GUI](http://www.playwitharena.de/), [CuteChess](https://cutechess.com/)) for actually playing games.

## Status

**Active development.** Core engine complete and playing legal chess. Currently improving search strength and evaluation.

### Completed
1. Board and piece representation + console print ✅
2. Pseudo-legal move generation per piece type ✅
3. Applying moves to board state ✅
4. UCI protocol (`uci` / `isready` / `position` / `go` / `quit`) ✅
5. Check detection, filtering to fully-legal moves ✅
6. Checkmate / stalemate detection ✅
7. First full end-to-end game via Arena/CuteChess ✅
8. Negamax search with alpha-beta pruning (depth 3) ✅
9. Castling and en passant ✅
10. Draw detection (50-move rule, threefold repetition) ✅
11. Code quality — Checkstyle enforced via Claude Code hook ✅

### Planned
- **#22** Move ordering (MVV-LVA) — better alpha-beta cutoffs
- **#23** Quiescence search — eliminate horizon effect on captures
- **#24** Piece-square tables — positional evaluation
- **#25** Perft tests — move generation correctness benchmark

## Project structure

```
com.example.chess
├── board   → Board, Square, Piece, PieceType, Color
├── moves   → Move, MoveGenerator, MoveExecutor, LegalMoveFilter
├── rules   → CheckDetector, GameStateEvaluator
├── search  → SearchEngine (negamax + alpha-beta), Evaluator
├── uci     → UciEngine (UCI protocol over stdin/stdout)
└── Main    → entry point
```

## Building and running

No build tool (Maven/Gradle) — plain `javac`/`java`.

```bash
javac -d out $(find src -name "*.java")
java -cp out com.example.chess.Main
```

The engine waits for UCI commands on stdin and replies on stdout.

## Connecting to a GUI (CuteChess)

1. Download [CuteChess](https://cutechess.com/) and install it
2. Compile the engine: `javac -d out $(find src -name "*.java")`
3. In CuteChess: **Tools → Settings → Engines → Add engine**
   - Name: `uci-chess-engine`
   - Command: full path to `engine.bat`
   - Protocol: `UCI`
4. Start a new game: **Game → New game**, select the engine as one of the players

## Testing

Tests use JUnit 5 (Jupiter) via the standalone console launcher jar — no build tool needed.

Download the jar once:
```bash
mkdir -p lib
curl -L -o lib/junit-platform-console-standalone-1.12.2.jar \
  https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.12.2/junit-platform-console-standalone-1.12.2.jar
```

Run tests:
```bash
find src test -name "*.java" > sources.txt
javac -cp lib/junit-platform-console-standalone-1.12.2.jar -d out @sources.txt
java -jar lib/junit-platform-console-standalone-1.12.2.jar --class-path out --scan-class-path
```

Test sources live in `test/`, mirroring the `src/` package structure. Currently 54 tests covering move generation, castling, en passant, promotions, check detection, search, and UCI parsing.

## Code quality

[Checkstyle](https://checkstyle.org/) 10.26.1 is configured in `.claude/checkstyle.xml` and runs automatically after every Java file edit via a Claude Code PostToolUse hook. Rules enforced: naming conventions, method length (≤40 lines), cyclomatic complexity (≤10), NeedBraces, MagicNumber, EmptyCatchBlock, UnusedImports.

## License

MIT — see [LICENSE](LICENSE).
