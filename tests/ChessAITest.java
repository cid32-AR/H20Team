import game.Game;
import game.GameState;
import game.ChessMove;
import model.Color;
import model.Position;
import ai.ChessAI;

public class ChessAITest {

    public static void main(String[] args) {
        testOpeningMove();
        testCheckmate();
        testNoLegalMoves();
        testOriginalGameUnchanged();

        System.out.println("All ChessAI tests passed.");
    }

    private static void testOpeningMove() {
        Game game = new Game();

        game.move(
            Position.fromAlgebraic("e2"),
            Position.fromAlgebraic("e4")
        );

        ChessMove move = ChessAI.chooseMove(game.saveState());

        require(move != null, "AI must return an opening move.");

        boolean legal = false;

        for (ChessMove candidate : game.getLegalMoves()) {
            if (candidate.getFrom().getRow() == move.getFrom().getRow() &&
                candidate.getFrom().getColumn() == move.getFrom().getColumn() &&
                candidate.getTo().getRow() == move.getTo().getRow() &&
                candidate.getTo().getColumn() == move.getTo().getColumn()) {
                legal = true;
                break;
            }
        }

        require(legal, "AI opening move must be legal.");

        System.out.println("Opening move test passed.");
    }

    private static void testCheckmate() {
        Game game = createMatePosition();

        ChessMove move = ChessAI.chooseMove(game.saveState());

        require(move != null, "AI must find a move.");

        game.move(move.getFrom(), move.getTo());

        require(
            game.getWinner() == Color.BLACK,
            "AI must choose the available checkmate."
        );

        System.out.println("Checkmate test passed.");
    }

    private static void testNoLegalMoves() {
        Game game = createMatePosition();

        game.move(
            Position.fromAlgebraic("d8"),
            Position.fromAlgebraic("h4")
        );

        ChessMove move = ChessAI.chooseMove(game.saveState());

        require(
            move == null,
            "AI must return null after checkmate."
        );

        System.out.println("No legal moves test passed.");
    }

    private static void testOriginalGameUnchanged() {
        Game game = new Game();

        game.move(
            Position.fromAlgebraic("e2"),
            Position.fromAlgebraic("e4")
        );

        Color originalTurn = game.getCurrentTurn();
        int originalMoveCount = game.getLegalMoves().size();

        GameState state = game.saveState();

        ChessAI.chooseMove(state);

        require(
            game.getCurrentTurn() == originalTurn,
            "AI must not change the original turn."
        );

        require(
            game.getLegalMoves().size() == originalMoveCount,
            "AI must not change the original legal moves."
        );

        require(
            game.getPiece(Position.fromAlgebraic("e4")) != null,
            "Original pawn must remain on e4."
        );

        System.out.println("Original game state test passed.");
    }

    private static Game createMatePosition() {
        Game game = new Game();

        game.move(
            Position.fromAlgebraic("f2"),
            Position.fromAlgebraic("f3")
        );

        game.move(
            Position.fromAlgebraic("e7"),
            Position.fromAlgebraic("e5")
        );

        game.move(
            Position.fromAlgebraic("g2"),
            Position.fromAlgebraic("g4")
        );

        return game;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
