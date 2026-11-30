
# H20Team — Phase 3 UML Class Diagram

```mermaid
classDiagram
    direction LR

    class ChessMainWindow {
        -Game sharedGame
        -BoardPanel boardPanel
        -HistoryPanel historyPanel
        -DisplaySettings displaySettings
        -JLabel statusLabel
        -boolean computerMode
        -SwingWorker computerWorker
        -changeMode(playAgainstComputer: boolean) void
        -updateStatus() void
        -startComputerMove() void
        -cancelComputerMove() void
        +getGame() Game
        +getBoardPanel() BoardPanel
    }

    class BoardPanel {
        -Game game
        -HistoryPanel historyPanel
        -DisplaySettings displaySettings
        -Runnable statusUpdater
        -BooleanSupplier computerTurnCheck
        -Runnable beforeStateReplacement
        +setHistoryPanel(panel: HistoryPanel) void
        +setStatusUpdater(updater: Runnable) void
        +setDisplaySettings(settings: DisplaySettings) void
        ~setComputerTurnCheck(check: BooleanSupplier) void
        ~playComputerMove(from: Position, to: Position) boolean
        +refreshBoard() void
    }

    class HistoryPanel {
        -Game game
        -BoardPanel boardPanel
        -Stack~GameState~ stateHistory
        +saveCurrentState() void
        +discardLastState() void
        +logMove(moveText: String) void
        +logCapture(captureText: String) void
        -undoMove() void
        +clearHistory() void
    }

    class GameMenuBar {
        -Game game
        -BoardPanel boardPanel
        -HistoryPanel historyPanel
        -newGame() void
        -saveGame() void
        -loadGame() void
    }

    class SettingsDialog {
        -DisplaySettings settings
        -Runnable refreshBoard
        -applyChanges() void
    }

    class DisplaySettings {
        -Color lightSquareColor
        -Color darkSquareColor
        -PieceStyle pieceStyle
        -int squareSize
        +apply(light: Color, dark: Color, style: PieceStyle, size: int) void
        +displayPiece(pieceCode: String) String
        +getSquareSize() int
    }

    class Game {
        -Board board
        -Color currentTurn
        -Color winner
        +move(from: Position, to: Position) MoveResult
        +isInCheck(color: Color) boolean
        +getLegalMoves() List~ChessMove~
        +getPiece(position: Position) Piece
        +getCurrentTurn() Color
        +getWinner() Color
        +saveState() GameState
        +loadState(state: GameState) void
        +reset() void
    }

    class ChessMove {
        -Position from
        -Position to
        +getFrom() Position
        +getTo() Position
    }

    class ChessAI {
        +chooseMove(state: GameState) ChessMove
        -evaluate(game: Game, computerColor: Color) int
        -getPieceValue(piece: Piece) int
    }

    class Board {
        -Piece[][] squares
        +initializeBoard() void
        +getPiece(position: Position) Piece
        +setPiece(position: Position, piece: Piece) void
        +isPathClear(from: Position, to: Position) boolean
        +replacePieces(squares: Piece[][]) void
    }

    class GameState {
        -List~PieceState~ pieces
        -Color currentTurn
        -Color winner
        +getPieces() List~PieceState~
        +getCurrentTurn() Color
        +getWinner() Color
    }

    class PieceState {
        -String type
        -Color color
        -int row
        -int column
        +getType() String
        +getColor() Color
        +getRow() int
        +getColumn() int
    }

    class GameStateFile {
        +write(path: Path, state: GameState) void
        +read(path: Path) GameState
    }

    class MoveResult {
        <<enumeration>>
        MOVED
        CAPTURED
        INVALID_MOVE
        GAME_OVER
        KING_CAPTURED
    }

    class Piece {
        <<abstract>>
        #Color color
        #Position position
        +possibleMoves() List~Position~
        +isValidMove(destination: Position, board: Board) boolean
        +getSymbol() String
        +getColor() Color
        +getPosition() Position
        +setPosition(position: Position) void
    }

    class Pawn
    class Rook
    class Knight
    class Bishop
    class Queen
    class King

    class Position {
        -int row
        -int column
        +fromAlgebraic(notation: String) Position
        +getRow() int
        +getColumn() int
    }

    class Color {
        -String name
        +toString() String
    }

    ChessMainWindow "1" *-- "1" BoardPanel : contains
    ChessMainWindow "1" *-- "1" HistoryPanel : contains
    ChessMainWindow "1" *-- "1" GameMenuBar : installs
    ChessMainWindow --> Game : manages
    ChessMainWindow --> DisplaySettings : configures
    ChessMainWindow ..> SettingsDialog : opens
    ChessMainWindow ..> ChessAI : requests move

    BoardPanel --> Game : sends moves
    BoardPanel --> HistoryPanel : records moves
    BoardPanel --> DisplaySettings : uses
    HistoryPanel --> Game : restores game
    HistoryPanel ..> GameState : keeps snapshots
    GameMenuBar --> Game : manages game
    GameMenuBar ..> GameStateFile : saves and loads
    SettingsDialog --> DisplaySettings : changes

    Game "1" *-- "1" Board : owns
    Board "1" o-- "0..32" Piece : holds
    Game ..> ChessMove : generates
    Game ..> MoveResult : returns
    Game ..> GameState : saves and restores
    Piece --> Position : occupies
    Piece ..> Board : checks rules
    ChessMove --> Position : from and to
    GameState "1" *-- "0..32" PieceState : stores
    GameStateFile ..> GameState : serializes
    ChessAI ..> GameState : reads snapshot
    ChessAI ..> Game : simulates
    ChessAI ..> ChessMove : returns

    Piece <|-- Pawn
    Piece <|-- Rook
    Piece <|-- Knight
    Piece <|-- Bishop
    Piece <|-- Queen
    Piece <|-- King
```

*`PieceState` represents the nested Java class `GameState.PieceState`. The game uses `model.Color`; display settings use `java.awt.Color`. The `KING_CAPTURED` enum constant remains for compatibility but is not used to determine a Phase 3 victory.*
