import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import game.ChessMove;
import game.Game;
import game.GameState;
import game.GameStateFile;
import game.MoveResult;
import model.Color;
import model.Position;
import pieces.Piece;

/**
 * Phase 3 backend tests for game.Game, game.ChessMove, and save/load.
 * Runs with: java -cp out tests.GameBackendTests
 */
public final class GameBackendTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testLegalMoveChangesTurnAndBoard();
        testCaptureRemovesPiece();
        testIllegalMoveLeavesBoardAndTurnUnchanged();
        testRejectedTentativeCaptureRestoresBoardAndTurn();
        testWrongTurnRejected();
        testPinnedPieceOffLineRejected();
        testKingCaptureRejected();
        testIsInCheck();
        testGetLegalMovesFiltersKingSafety();
        testGetLegalMovesDoesNotMutate();
        testCheckmateSequence();
        testAfterMateGameOverAndEmptyLegalMoves();
        testSaveLoadRoundtrip();
        testSaveWithoutKingRejectedOnLoad();
        testSaveWithoutKingRejectedOnWrite();

        System.out.println();
        System.out.println("Passed: " + passed + ", Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- Tests ----------

    private static void testLegalMoveChangesTurnAndBoard() {
        Game g = new Game();
        check(g.getCurrentTurn() == Color.WHITE, "New game starts with White to move");
        MoveResult r = g.move(Position.fromAlgebraic("e2"), Position.fromAlgebraic("e4"));
        check(r == MoveResult.MOVED, "e2-e4 returns MOVED");
        check(g.getCurrentTurn() == Color.BLACK, "Turn switches to Black after White move");
        check(g.getPiece(Position.fromAlgebraic("e2")) == null, "e2 is empty after e2-e4");
        Piece p = g.getPiece(Position.fromAlgebraic("e4"));
        check(p != null && p.getClass().getSimpleName().equals("Pawn")
                && p.getColor() == Color.WHITE, "e4 holds a White pawn after e2-e4");
    }

    private static void testCaptureRemovesPiece() {
        Game g = new Game();
        g.move(Position.fromAlgebraic("e2"), Position.fromAlgebraic("e4"));
        g.move(Position.fromAlgebraic("d7"), Position.fromAlgebraic("d5"));
        MoveResult r = g.move(Position.fromAlgebraic("e4"), Position.fromAlgebraic("d5"));
        check(r == MoveResult.CAPTURED, "e4xd5 returns CAPTURED");
        check(g.getPiece(Position.fromAlgebraic("e4")) == null, "e4 is empty after capture");
        Piece captured = g.getPiece(Position.fromAlgebraic("d5"));
        check(captured != null && captured.getColor() == Color.WHITE
                && captured.getClass().getSimpleName().equals("Pawn"),
                "d5 holds a White pawn after capture");
        check(g.getCurrentTurn() == Color.BLACK, "Turn switches to Black after capture");
    }

    private static void testIllegalMoveLeavesBoardAndTurnUnchanged() {
        Game g = new Game();
        String before = boardSignature(g);
        MoveResult r = g.move(Position.fromAlgebraic("e2"), Position.fromAlgebraic("e5"));
        check(r == MoveResult.INVALID_MOVE, "e2-e5 (three squares) returns INVALID_MOVE");
        check(before.equals(boardSignature(g)), "Board and turn unchanged after illegal move");
    }

    private static void testRejectedTentativeCaptureRestoresBoardAndTurn() {
        // White knight on e2 is pinned to the White king by the Black rook on e8.
        // The knight's capture e2xd4 would expose the king, so it must be rejected,
        // and the Black pawn on d4 must still be there afterward.
        Game g = customGame(Color.WHITE,
                "King WHITE 0 4",   // e1
                "Knight WHITE 1 4", // e2
                "King BLACK 7 0",   // a8
                "Rook BLACK 7 4",   // e8
                "Pawn BLACK 3 3");  // d4
        String before = boardSignature(g);
        MoveResult r = g.move(Position.fromAlgebraic("e2"), Position.fromAlgebraic("d4"));
        check(r == MoveResult.INVALID_MOVE,
                "Pinned knight tentative capture e2xd4 is rejected");
        check(before.equals(boardSignature(g)),
                "Board, turn, knight, and captured pawn restored after rejected capture");
        check(g.getPiece(Position.fromAlgebraic("e2")) != null,
                "Knight is still on e2 after rejection");
        check(g.getPiece(Position.fromAlgebraic("d4")) != null,
                "Black pawn is still on d4 after rejected tentative capture");
    }

    private static void testWrongTurnRejected() {
        Game g = new Game();
        MoveResult r = g.move(Position.fromAlgebraic("e7"), Position.fromAlgebraic("e5"));
        check(r == MoveResult.INVALID_MOVE, "Black move on White's turn is rejected");
        check(g.getCurrentTurn() == Color.WHITE, "Turn still White after wrong-turn rejection");
    }

    private static void testPinnedPieceOffLineRejected() {
        // White rook on e2 is pinned to the king on e1 by the Black rook on e8.
        // Moving off the e-file exposes the king; moving along the e-file stays legal.
        Game g = customGame(Color.WHITE,
                "King WHITE 0 4",  // e1
                "Rook WHITE 1 4",  // e2
                "King BLACK 7 0",  // a8
                "Rook BLACK 7 4"); // e8
        String before = boardSignature(g);
        MoveResult r = g.move(Position.fromAlgebraic("e2"), Position.fromAlgebraic("d2"));
        check(r == MoveResult.INVALID_MOVE, "Pinned rook e2-d2 is rejected");
        check(before.equals(boardSignature(g)), "Board unchanged after off-line pin rejection");
    }

    private static void testKingCaptureRejected() {
        Game g = customGame(Color.WHITE,
                "King WHITE 0 4",  // e1
                "Queen WHITE 6 4", // e7
                "King BLACK 7 4"); // e8
        String before = boardSignature(g);
        MoveResult r = g.move(Position.fromAlgebraic("e7"), Position.fromAlgebraic("e8"));
        check(r == MoveResult.INVALID_MOVE, "e7xe8 (king capture) is rejected");
        check(before.equals(boardSignature(g)), "Board unchanged after king-capture attempt");
        check(g.getPiece(Position.fromAlgebraic("e8")) != null,
                "Black king still on e8 after rejected capture");
    }

    private static void testIsInCheck() {
        Game g = customGame(Color.WHITE,
                "King WHITE 0 4",  // e1
                "King BLACK 7 0",  // a8
                "Rook BLACK 6 4"); // e7
        check(g.isInCheck(Color.WHITE), "White king on e1 is in check from rook on e7");
        check(!g.isInCheck(Color.BLACK), "Black king on a8 is not in check");
    }

    private static void testGetLegalMovesFiltersKingSafety() {
        Game g = customGame(Color.WHITE,
                "King WHITE 0 4",  // e1
                "Rook WHITE 1 4",  // e2
                "King BLACK 7 0",  // a8
                "Rook BLACK 7 4"); // e8
        List<ChessMove> moves = g.getLegalMoves();
        check(!moveIn(moves, "e2", "d2"), "Pinned rook off-file move e2-d2 is not legal");
        check(!moveIn(moves, "e2", "f2"), "Pinned rook off-file move e2-f2 is not legal");
        check(moveIn(moves, "e2", "e3"), "Pinned rook along pin line e2-e3 is legal");
        check(moveIn(moves, "e2", "e8"), "Pinned rook capturing attacker e2xe8 is legal");
        check(moveIn(moves, "e1", "d1"), "King escape e1-d1 is in legal moves");
    }

    private static void testGetLegalMovesDoesNotMutate() {
        Game g = new Game();
        g.move(Position.fromAlgebraic("e2"), Position.fromAlgebraic("e4"));
        String before = boardSignature(g);
        List<ChessMove> moves = g.getLegalMoves();
        check(!moves.isEmpty(), "getLegalMoves returns non-empty list for active position");
        check(before.equals(boardSignature(g)),
                "getLegalMoves leaves board, turn, and winner unchanged");
    }

    private static void testCheckmateSequence() {
        Game g = new Game();
        MoveResult r1 = g.move(Position.fromAlgebraic("f2"), Position.fromAlgebraic("f3"));
        MoveResult r2 = g.move(Position.fromAlgebraic("e7"), Position.fromAlgebraic("e5"));
        MoveResult r3 = g.move(Position.fromAlgebraic("g2"), Position.fromAlgebraic("g4"));
        MoveResult r4 = g.move(Position.fromAlgebraic("d8"), Position.fromAlgebraic("h4"));

        check(r1 == MoveResult.MOVED, "f2-f3 accepted");
        check(r2 == MoveResult.MOVED, "e7-e5 accepted");
        check(r3 == MoveResult.MOVED, "g2-g4 accepted");
        check(r4 == MoveResult.MOVED, "d8-h4 (mate) returns MOVED");
        check(r4 != MoveResult.KING_CAPTURED, "Phase 3 mate is never KING_CAPTURED");
        check(g.getWinner() == Color.BLACK, "Winner is Black after mate");
        check(g.getCurrentTurn() == Color.WHITE, "Current turn is mated side (White)");
        check(g.getPiece(Position.fromAlgebraic("e1")) != null, "White king still on board");
        check(g.getPiece(Position.fromAlgebraic("e8")) != null, "Black king still on board");
        check(g.isInCheck(Color.WHITE), "White is in check after mate");
    }

    private static void testAfterMateGameOverAndEmptyLegalMoves() {
        Game g = new Game();
        g.move(Position.fromAlgebraic("f2"), Position.fromAlgebraic("f3"));
        g.move(Position.fromAlgebraic("e7"), Position.fromAlgebraic("e5"));
        g.move(Position.fromAlgebraic("g2"), Position.fromAlgebraic("g4"));
        g.move(Position.fromAlgebraic("d8"), Position.fromAlgebraic("h4"));

        String before = boardSignature(g);
        List<ChessMove> moves = g.getLegalMoves();
        check(moves.isEmpty(), "getLegalMoves returns empty after mate");
        check(before.equals(boardSignature(g)),
                "getLegalMoves leaves state unchanged after mate");

        MoveResult r = g.move(Position.fromAlgebraic("e2"), Position.fromAlgebraic("e4"));
        check(r == MoveResult.GAME_OVER, "Move after mate returns GAME_OVER");
    }

    private static void testSaveLoadRoundtrip() {
        Game g = new Game();
        g.move(Position.fromAlgebraic("e2"), Position.fromAlgebraic("e4"));
        GameState saved = g.saveState();
        Game g2 = new Game();
        g2.loadState(saved);
        check(g2.getCurrentTurn() == g.getCurrentTurn(), "Roundtrip preserves turn");
        check(g2.getPiece(Position.fromAlgebraic("e4")) != null, "Roundtrip preserves e4 pawn");
        check(g2.getPiece(Position.fromAlgebraic("e2")) == null, "Roundtrip preserves empty e2");
    }

    private static void testSaveWithoutKingRejectedOnLoad() {
        List<GameState.PieceState> pieces = new ArrayList<>();
        pieces.add(new GameState.PieceState("King", Color.WHITE, 0, 4));
        pieces.add(new GameState.PieceState("Pawn", Color.BLACK, 6, 0));
        GameState state = new GameState(pieces, Color.WHITE, null);
        Game g = new Game();
        try {
            g.loadState(state);
            check(false, "loadState rejects save without Black king");
        } catch (IllegalArgumentException e) {
            check(true, "loadState rejects save without Black king");
        }
    }

    private static void testSaveWithoutKingRejectedOnWrite() throws Exception {
        List<GameState.PieceState> pieces = new ArrayList<>();
        pieces.add(new GameState.PieceState("King", Color.WHITE, 0, 4));
        pieces.add(new GameState.PieceState("Pawn", Color.BLACK, 6, 0));
        GameState state = new GameState(pieces, Color.WHITE, null);
        Path tmp = Files.createTempFile("noking", ".chess");
        try {
            GameStateFile.write(tmp, state);
            check(false, "GameStateFile.write rejects save without Black king");
        } catch (IllegalArgumentException e) {
            check(true, "GameStateFile.write rejects save without Black king");
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    // ---------- Helpers ----------

    private static void check(boolean condition, String description) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + description);
        } else {
            failed++;
            System.out.println("FAIL: " + description);
        }
    }

    private static Color color(String name) {
        return "WHITE".equals(name) ? Color.WHITE : Color.BLACK;
    }

    /**
     * Builds a Game from a custom position. Each spec is "Type COLOR row col".
     * Both kings must be present, as required by the new loadState validation.
     */
    private static Game customGame(Color turn, String... specs) {
        List<GameState.PieceState> pieces = new ArrayList<>();
        for (String spec : specs) {
            String[] parts = spec.trim().split("\\s+");
            pieces.add(new GameState.PieceState(
                    parts[0], color(parts[1]),
                    Integer.parseInt(parts[2]), Integer.parseInt(parts[3])));
        }
        Game g = new Game();
        g.loadState(new GameState(pieces, turn, null));
        return g;
    }

    private static boolean moveIn(List<ChessMove> moves, String fromAlg, String toAlg) {
        Position f = Position.fromAlgebraic(fromAlg);
        Position t = Position.fromAlgebraic(toAlg);
        for (ChessMove m : moves) {
            if (m.getFrom().getRow() == f.getRow()
                    && m.getFrom().getColumn() == f.getColumn()
                    && m.getTo().getRow() == t.getRow()
                    && m.getTo().getColumn() == t.getColumn()) {
                return true;
            }
        }
        return false;
    }

    private static String boardSignature(Game g) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = g.getPiece(new Position(r, c));
                sb.append(p == null ? "--" : p.getSymbol()).append(' ');
            }
            sb.append('/');
        }
        sb.append(" turn=").append(g.getCurrentTurn());
        sb.append(" winner=").append(g.getWinner());
        return sb.toString();
    }

    private GameBackendTests() {
        // Utility class.
    }
}