
# H20Team — Phase 3 UML Class Diagram

```mermaid
classDiagram
    direction LR

    class ChessMainWindow {
        -Game sharedGame
        -BoardPanel boardPanel
        -DisplaySettings displaySettings
        -JLabel statusLabel
        -updateStatus() void
        +getGame() Game
        +getBoardPanel() BoardPanel
    }

    class BoardPanel {
        -Game game
        -HistoryPanel historyPanel
        -Runnable statusUpdater
        -DisplaySettings displaySettings
        +setHistoryPanel(panel: HistoryPanel) void
        +setStatusUpdater(updater: Runnable) void
        +setDisplaySettings(settings: DisplaySettings) void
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
        +getLegalMoves() List~ChessMove~
        +isInCheck(color: Color) boolean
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
        +movePieceForGui(from: Position, to: Position, turn: Color) Piece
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

    BoardPanel --> Game : sends moves
    BoardPanel --> HistoryPanel : logs moves
    BoardPanel --> DisplaySettings : appearance

    HistoryPanel --> Game : restores
    HistoryPanel ..> GameState : stores snapshots

    GameMenuBar --> Game : controls
    GameMenuBar ..> GameStateFile : saves and loads

    SettingsDialog --> DisplaySettings : modifies

    Game "1" *-- "1" Board : owns
    Board "1" o-- "0..32" Piece : contains

    Game ..> ChessMove : generates
    Game ..> MoveResult : returns
    Game ..> GameState : saves state

    Piece --> Position : occupies
    Piece ..> Board : validates moves

    ChessMove --> Position : from and to

    GameState "1" *-- "0..32" PieceState : contains
    GameStateFile ..> GameState : serializes

    ChessAI ..> GameState : receives snapshot
    ChessAI ..> Game : evaluates moves
    ChessAI ..> ChessMove : returns move

    Piece <|-- Pawn
    Piece <|-- Rook
    Piece <|-- Knight
    Piece <|-- Bishop
    Piece <|-- Queen
    Piece <|-- King
```
