# uci-chess-engine

A chess engine written in plain Java (no build tools, no external dependencies), speaking the [UCI (Universal Chess Interface)](https://en.wikipedia.org/wiki/Universal_Chess_Interface) protocol over stdin/stdout. This means the engine itself never draws a board or handles a mouse click — it plugs straight into any existing free UCI-compatible GUI (e.g. [Arena Chess GUI](http://www.playwitharena.de/), [CuteChess](https://cutechess.com/)) for actually playing a game.

## Status

MVP complete. All 7 planned stages done — the engine plays fully legal chess (check detection, checkmate/stalemate, pawn promotion, FEN support) and speaks UCI over stdin/stdout. Plugs into any UCI-compatible GUI.

Planned build stages:
1. Board and piece representation + console print ✅
2. Pseudo-legal move generation per piece type ✅
3. Applying moves to board state ✅
4. UCI protocol skeleton (`uci` / `isready` / `position` / `go` / `quit`) ✅
5. Check detection, filtering to fully-legal moves ✅
6. Checkmate / stalemate detection ✅
7. First full end-to-end game via Arena/CuteChess ✅

Deferred for later (post-MVP): castling, en passant, draw rules (50-move, repetition, dead position), a real move-search AI (evaluation function, minimax, alpha-beta pruning), UCI time controls, PGN save/load.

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

The engine waits for UCI commands on stdin and replies on stdout.

## Connecting to a GUI (CuteChess)

1. Download [CuteChess](https://cutechess.com/) and install it
2. Compile the engine: `javac -d out $(find src -name "*.java")`
3. In CuteChess: **Tools → Settings → Engines → Add engine**
   - Name: `uci-chess-engine`
   - Command: full path to `engine.bat` (e.g. `C:\path\to\uci-chess-engine\engine.bat`)
   - Protocol: `UCI`
4. Start a new game: **Game → New game**, select the engine as one of the players
5. Play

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
