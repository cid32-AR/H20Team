# H20Team

CS 3354 — Chess Game Project  
**Team:** Andres, Ben, Alex, Jon

## Phase 3 — Integrated Chess Game

Phase 3 connects the Java chess model from Phase 1 to the Swing GUI from Phase 2. The graphical game enforces legal moves, captures, alternating turns, check, and checkmate. Unlike Phase 2, **the game ends at checkmate, not when a King is captured**.

### Run the current GUI (Windows PowerShell)

Install a Java Development Kit (JDK) and open a terminal in the repository root. The following assumes the completed Phase 3 code has been merged into the branch you cloned.

```powershell
git clone --branch phase3-integration https://github.com/cid32-AR/H20Team.git
cd H20Team
$javaFiles = (Get-ChildItem -Path .\src -Recurse -Filter *.java -File).FullName
javac -encoding UTF-8 -d out $javaFiles
java -cp out gui.ChessMainWindow
```

If you already downloaded the project or have the repository locally, skip `git clone` and `cd H20Team`, and run the compile and launch commands from the project folder. The clone command above checks out the `phase3-integration` branch.

### How to play

- **Local Two Player** is the default mode. White moves first, followed by Black.
- Select a piece and then its destination, or drag a piece to its destination square.
- Invalid moves are rejected. A player cannot make a move that leaves their own King in check.
- The status area displays whose turn it is and whether the active King is in check.
- The game announces the winner when checkmate occurs and prevents additional moves.
- **Play vs Computer** is available in the mode selector. The human plays White, and the computer automatically plays Black. Changing modes starts a new game.
- **Undo Last Move** restores previous moves; in computer mode, it returns to the previous human decision when available.
- The **Game** menu provides New Game, Save Game, and Load Game. Settings customize board colors, piece appearance, and square size.

### Phase 3 features

- Legal movement and capturing through `Game.move()`.
- Rejection of moves that expose the moving side's King to check.
- Legal-move generation, check detection, and checkmate detection.
- Move history, captured-piece history, Undo, save/load, and appearance settings.
- A computer opponent (`ChessAI`) using a two-ply lookahead, material evaluation, and checkmate scoring.
- Computer moves applied through the same game and GUI move-handling path as human moves.

### UML class diagram

[View the Phase 3 UML class diagram](docs/phase3/Phase3_UML.md).

The diagram shows the project classes, their important attributes and methods, inheritance, and connections among the Swing GUI, backend, and computer opponent.

### Tests

The provided automated test programs compile and run without an external testing framework. After compiling the application, run:

```powershell
$testFiles = (Get-ChildItem -Path .\tests -Filter *.java -File).FullName
javac -encoding UTF-8 -cp out -d out $testFiles
java -cp out GameBackendTests
java -cp out GameStateFileTest
java -cp out ai.ChessAITest
```

In a local test of the Phase 3 integration ZIP, the backend suite passed **49 checks**, the save-file suite passed **13 checks**, and all **4 AI scenarios** passed. A separate GUI smoke test also verified mouse movement, an automatic computer reply, computer-mode Undo, checkmate notification, and Undo after checkmate. These local results do not replace manual testing on the final submitted build.

### Optional rules and known limitations

- Castling, en passant, pawn promotion, stalemate, and other draw conditions are **not implemented**.
- The computer opponent uses a limited two-ply lookahead rather than a full chess engine.
- Saved games restore the board and game status; move and capture history is cleared when loading a saved game.
- The console program (`java -cp out Main`) remains available but uses its earlier console move-handling path. The Phase 3 rules are integrated into the Swing GUI.

## Earlier phases

### Phase 1 — Console Chess

The original console version introduced the board, piece classes, position notation, and basic movement validation. To run it after compiling:

```powershell
java -cp out Main
```

Enter moves such as `E2 E4` or type `quit` to exit.

### Phase 2 — Swing Chess

Phase 2 added the visual 8×8 board, click/drag movement, game history, captures, Undo, New Game, Save/Load, and settings. Its simplified victory condition was King capture; this was replaced by checkmate in Phase 3.

## Submission

The final submission includes the GitHub repository link and a PDF with a screenshot of the running Phase 3 GUI, the UML class diagram, and brief notes describing the completed features and known limitations.
