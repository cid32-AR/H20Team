package game;

import model.Position;

/**
 * A legal or attempted chess move from one square to another.
 */
public final class ChessMove {
    private final Position from;
    private final Position to;

    /**
     * Creates a move.
     *
     * @param from starting square
     * @param to destination square
     */
    public ChessMove(Position from, Position to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Both move positions are required.");
        }
        this.from = from;
        this.to = to;
    }

    /** @return the starting square */
    public Position getFrom() {
        return from;
    }

    /** @return the destination square */
    public Position getTo() {
        return to;
    }
}