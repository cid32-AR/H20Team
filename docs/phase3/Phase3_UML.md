
# H20Team — UML Class Diagram

```mermaid
classDiagram
    direction LR

    class ChessMainWindow {
        -BoardPanel boardPanel
        -HistoryPanel historyPanel
        -Game sharedGame
        -DisplaySettings displaySettings
        +getGame() Game
        +getBoardPanel() BoardPanel
    }

    class BoardPanel {
        -Game game
        -HistoryPanel historyPanel
        -DisplaySettings displaySettings
        -int squareSize
        +setHistoryPanel(historyPanel: HistoryPanel) void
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
        +getPiece(position: Position) Piece
        +getCurrentTurn() Color
        +getWinner() Color
        +saveState() GameState
        +loadState(state: GameState) void
        +reset() void
    }

    class Board {
        -Piece[][] squares
        +initializeBoard() void
        +getPiece(position: Position) Piece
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
        KING_CAPTURED
        INVALID_MOVE
        GAME_OVER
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
    ChessMainWindow --> Game : shares
    ChessMainWindow --> DisplaySettings : settings
    ChessMainWindow ..> SettingsDialog : opens

    BoardPanel --> Game : displays
    BoardPanel --> HistoryPanel : records
    BoardPanel --> DisplaySettings : appearance

    HistoryPanel --> Game : restores state
    HistoryPanel --> BoardPanel : refreshes
    HistoryPanel --> GameState : snapshots

    GameMenuBar --> Game : manages
    GameMenuBar --> BoardPanel : refreshes
    GameMenuBar --> HistoryPanel : clears
    GameMenuBar ..> GameStateFile : saves and loads

    SettingsDialog --> DisplaySettings : modifies

    Game "1" *-- "1" Board : owns
    Game ..> GameState : snapshots
    Game ..> MoveResult : returns

    Board "1" o-- "0..32" Piece : holds
    Piece --> Position : occupies
    Piece ..> Board : validates

    GameState "1" *-- "0..32" PieceState : stores
    GameStateFile ..> GameState : serializes

    Piece <|-- Pawn
    Piece <|-- Rook
    Piece <|-- Knight
    Piece <|-- Bishop
    Piece <|-- Queen
    Piece <|-- King
```
