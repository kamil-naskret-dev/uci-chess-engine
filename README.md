# uci-chess-engine

A chess engine written in plain Java (no build tools, no external dependencies), speaking the [UCI (Universal Chess Interface)](https://en.wikipedia.org/wiki/Universal_Chess_Interface) protocol over stdin/stdout. This means the engine itself never draws a board or handles a mouse click — it plugs straight into any existing free UCI-compatible GUI (e.g. [Arena Chess GUI](http://www.playwitharena.de/), [CuteChess](https://cutechess.com/)) for actually playing a game.

## Status

Work in progress — learning project. Stages 1–4 done (board, pseudo-legal move generation, applying moves, UCI protocol skeleton). Engine now speaks UCI over stdin/stdout and picks a random legal move on `go` (placeholder — real move selection comes later). Next: check detection.

Planned build stages:
1. Board and piece representation + console print
2. Pseudo-legal move generation per piece type
3. Applying moves to board state
4. UCI protocol skeleton (`uci` / `isready` / `position` / `go` / `quit`) — first point a real GUI can connect
5. Check detection, filtering to fully-legal moves
6. Checkmate / stalemate detection
7. First full end-to-end game via Arena/CuteChess

Deferred for later (post-MVP): castling, en passant, pawn promotion, draw rules (50-move, repetition, dead position), a real move-search AI (evaluation function, minimax, alpha-beta pruning), UCI time controls, PGN save/load.

## Project structure

```
com.example.chess
├── board   -> Board, Square, Piece, PieceType, Color (board state)
├── moves   -> Move, per-piece move generation
├── rules   -> check / checkmate / stalemate detection
├── uci     -> UCI protocol parsing and stdin/stdout communication
└── Main    -> entry point
```

## Building and running

No build tool (Maven/Gradle) — plain `javac`/`java`.

```
javac -d out $(find src -name "*.java")
java -cp out com.example.chess.Main
```

`Main` now starts the UCI loop directly — the engine waits for commands on stdin (`uci`, `isready`, `position ...`, `go`, `quit`) and replies on stdout. Instructions for plugging it into a GUI (Arena/CuteChess) will be added once that's been tried end-to-end (stage 7).

## Testing

Tests use JUnit 5 (Jupiter) via the standalone console launcher jar — no build tool needed. The jar isn't committed to the repo (see `.gitignore`); download it once:

```
mkdir -p lib
curl -L -o lib/junit-platform-console-standalone-1.12.2.jar \
  https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.12.2/junit-platform-console-standalone-1.12.2.jar
```

Test sources live in `test/`, mirroring the `src/` package structure.

```
javac -d out $(find src -name "*.java")
javac -cp "out;lib/junit-platform-console-standalone-1.12.2.jar" -d out-test $(find test -name "*.java")
java -jar lib/junit-platform-console-standalone-1.12.2.jar execute -cp "out;out-test" --scan-classpath --details=tree
```

## License

MIT — see [LICENSE](LICENSE).
