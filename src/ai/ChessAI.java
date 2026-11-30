package ai;

import game.ChessMove;
import game.Game;
import game.GameState;
import model.Color;
import model.Position;
import pieces.Piece;

import java.util.List;

/**
 * Computer opponent using a two-ply minimax search.
 */
public final class ChessAI {

    private static final int CHECKMATE_SCORE = 100000;

    private ChessAI() {
    }

    public static ChessMove chooseMove(GameState state) {

        Game game = new Game();
        game.loadState(state);

        Color computerColor = state.getCurrentTurn();

        List<ChessMove> legalMoves = game.getLegalMoves();

        if (legalMoves.isEmpty()) {
            return null;
        }

        ChessMove bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        for (ChessMove move : legalMoves) {

            game.loadState(state);
            game.move(move.getFrom(), move.getTo());

            int score;

            if (game.getWinner() == computerColor) {
                score = CHECKMATE_SCORE;
            } else {

                GameState afterMove = game.saveState();

                List<ChessMove> opponentMoves =
                        game.getLegalMoves();

                if (opponentMoves.isEmpty()) {
                    score = evaluate(game, computerColor);
                } else {

                    score = Integer.MAX_VALUE;

                    for (ChessMove reply : opponentMoves) {

                        game.loadState(afterMove);

                        game.move(
                                reply.getFrom(),
                                reply.getTo()
                        );

                        int replyScore =
                                evaluate(game, computerColor);

                        score = Math.min(score, replyScore);
                    }
                }
            }

            // Keep the first legal move when scores are tied.
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    private static int evaluate(Game game, Color computerColor) {

        if (game.getWinner() != null) {
            return game.getWinner() == computerColor
                    ? CHECKMATE_SCORE
                    : -CHECKMATE_SCORE;
        }

        int score = 0;

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {

                Piece piece = game.getPiece(
                        new Position(row, column)
                );

                if (piece == null) {
                    continue;
                }

                int value = getPieceValue(piece);

                if (piece.getColor() == computerColor) {
                    score += value;
                } else {
                    score -= value;
                }
            }
        }

        return score;
    }

    private static int getPieceValue(Piece piece) {

        switch (piece.getClass().getSimpleName()) {

            case "Pawn":
                return 100;

            case "Knight":
                return 320;

            case "Bishop":
                return 330;

            case "Rook":
                return 500;

            case "Queen":
                return 900;

            case "King":
                return 0;

            default:
                return 0;
        }
    }
}