package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import board.Board;
import model.Color;
import model.Position;
import pieces.Bishop;
import pieces.King;
import pieces.Knight;
import pieces.Pawn;
import pieces.Piece;
import pieces.Queen;
import pieces.Rook;
import utils.InputParser;

/** Manages chess game state for the console and the Phase 2 GUI. */
public class Game {
    private static final int BOARD_SIZE = 8;

    private final Board board;
    private Color currentTurn;
    private Color winner;

    /** Creates a new game with White moving first. */
    public Game() {
        board = new Board();
        currentTurn = Color.WHITE;
    }

    /**
     * Returns the piece on a square.
     *
     * @param position square to look up
     * @return the piece, or null if the square is empty
     */
    public Piece getPiece(Position position) {
        return board.getPiece(position);
    }

    /** @return the color whose turn it is */
    public Color getCurrentTurn() {
        return currentTurn;
    }

    /**
     * Attempts a Phase 3 move. Enforces piece movement, captures,
     * alternating turns, check, and checkmate.
     *
     * @param from starting square
     * @param to destination square
     * @return the outcome of the move
     */
    public MoveResult move(Position from, Position to) {
        if (winner != null) {
            return MoveResult.GAME_OVER;
        }

        if (from == null || to == null) {
            return MoveResult.INVALID_MOVE;
        }

        Piece movingPiece;
        Piece targetPiece;
        try {
            movingPiece = board.getPiece(from);
            targetPiece = board.getPiece(to);
        } catch (IllegalArgumentException exception) {
            return MoveResult.INVALID_MOVE;
        }

        if (movingPiece == null) {
            return MoveResult.INVALID_MOVE;
        }
        if (movingPiece.getColor() != currentTurn) {
            return MoveResult.INVALID_MOVE;
        }
        if (targetPiece != null && targetPiece.getColor() == movingPiece.getColor()) {
            return MoveResult.INVALID_MOVE;
        }
        if (targetPiece instanceof King) {
            // Phase 3 never allows a king to be captured.
            return MoveResult.INVALID_MOVE;
        }
        if (!movingPiece.isValidMove(to, board)) {
            return MoveResult.INVALID_MOVE;
        }

        // Simulate the move to see whether it exposes our own king.
        board.setPiece(from, null);
        board.setPiece(to, movingPiece);
        boolean leavesKingInCheck = isInCheck(currentTurn);
        // Undo the simulation.
        board.setPiece(to, targetPiece);
        board.setPiece(from, movingPiece);

        if (leavesKingInCheck) {
            return MoveResult.INVALID_MOVE;
        }

        // Apply the move for real.
        board.setPiece(from, null);
        board.setPiece(to, movingPiece);

        Color movingColor = currentTurn;
        changeTurn();

        // Checkmate: the opponent is in check and has no legal reply.
        if (isInCheck(currentTurn) && getLegalMoves().isEmpty()) {
            winner = movingColor;
        }

        return targetPiece == null ? MoveResult.MOVED : MoveResult.CAPTURED;
    }

    /**
     * Reports whether the given color's king is attacked.
     * This method does not change the game.
     *
     * @param color color whose king to test
     * @return true if that king is in check
     */
    public boolean isInCheck(Color color) {
        Position kingPosition = findKing(color);
        if (kingPosition == null) {
            return false;
        }

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = board.getPiece(new Position(row, column));
                if (piece != null && piece.getColor() != color
                        && piece.isValidMove(kingPosition, board)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns all legal moves for the side whose turn it is.
     * Calling this method leaves the game unchanged.
     *
     * @return legal moves, or an empty list if play has ended or none exist
     */
    public List<ChessMove> getLegalMoves() {
        List<ChessMove> legalMoves = new ArrayList<>();
        if (winner != null) {
            return legalMoves;
        }

        for (int fromRow = 0; fromRow < BOARD_SIZE; fromRow++) {
            for (int fromColumn = 0; fromColumn < BOARD_SIZE; fromColumn++) {
                Position from = new Position(fromRow, fromColumn);
                Piece piece = board.getPiece(from);
                if (piece == null || piece.getColor() != currentTurn) {
                    continue;
                }

                for (int toRow = 0; toRow < BOARD_SIZE; toRow++) {
                    for (int toColumn = 0; toColumn < BOARD_SIZE; toColumn++) {
                        if (fromRow == toRow && fromColumn == toColumn) {
                            continue;
                        }
                        Position to = new Position(toRow, toColumn);
                        Piece target = board.getPiece(to);
                        if (target instanceof King) {
                            continue;
                        }
                        if (target != null && target.getColor() == piece.getColor()) {
                            continue;
                        }
                        if (!piece.isValidMove(to, board)) {
                            continue;
                        }

                        board.setPiece(from, null);
                        board.setPiece(to, piece);
                        boolean leavesKingInCheck = isInCheck(currentTurn);
                        board.setPiece(to, target);
                        board.setPiece(from, piece);

                        if (!leavesKingInCheck) {
                            legalMoves.add(new ChessMove(from, to));
                        }
                    }
                }
            }
        }
        return legalMoves;
    }

    /** Finds the king of the given color, or null if absent. */
    private Position findKing(Color color) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = board.getPiece(new Position(row, column));
                if (piece instanceof King && piece.getColor() == color) {
                    return new Position(row, column);
                }
            }
        }
        return null;
    }

    /** @return the winner's color, or null while the game is active */
    public Color getWinner() {
        return winner;
    }

    /** Restores the starting board and gives White the first turn. */
    public void reset() {
        board.initializeBoard();
        currentTurn = Color.WHITE;
        winner = null;
    }

    /** @return a snapshot of the board, current turn, and winner */
    public GameState saveState() {
        List<GameState.PieceState> pieces = new ArrayList<>();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int column = 0; column < BOARD_SIZE; column++) {
                Piece piece = board.getPiece(new Position(row, column));
                if (piece != null) {
                    pieces.add(new GameState.PieceState(
                            piece.getClass().getSimpleName(),
                            piece.getColor(), row, column));
                }
            }
        }

        return new GameState(pieces, currentTurn, winner);
    }

    /**
     * Restores a snapshot into this game.
     *
     * @param state snapshot to restore
     * @throws IllegalArgumentException if the snapshot contains invalid data
     */
    public void loadState(GameState state) {
        if (state == null) {
            throw new IllegalArgumentException("Game state is missing.");
        }

        // Build the new board first so a bad save leaves the current game intact.
        Piece[][] restoredSquares = new Piece[BOARD_SIZE][BOARD_SIZE];
        int whiteKings = 0;
        int blackKings = 0;

        for (GameState.PieceState savedPiece : state.getPieces()) {
            int row = savedPiece.getRow();
            int column = savedPiece.getColumn();

            if (row < 0 || row >= BOARD_SIZE
                    || column < 0 || column >= BOARD_SIZE) {
                throw new IllegalArgumentException("Saved square is outside the board.");
            }

            if (restoredSquares[row][column] != null) {
                throw new IllegalArgumentException("Two pieces occupy the same saved square.");
            }

            Piece restoredPiece = restorePiece(savedPiece);
            restoredSquares[row][column] = restoredPiece;

            if (restoredPiece instanceof King) {
                if (restoredPiece.getColor() == Color.WHITE) {
                    whiteKings++;
                } else {
                    blackKings++;
                }
            }
        }

        if (whiteKings != 1 || blackKings != 1) {
            throw new IllegalArgumentException(
                    "A saved game must contain exactly one king per side.");
        }

        board.replacePieces(restoredSquares);
        currentTurn = state.getCurrentTurn();
        winner = state.getWinner();
    }

    /** Recreates a piece from its saved type, color, and position. */
    private Piece restorePiece(GameState.PieceState savedPiece) {
        Color color = savedPiece.getColor();
        Position position = new Position(savedPiece.getRow(), savedPiece.getColumn());

        switch (savedPiece.getType()) {
            case "Pawn":
                return new Pawn(color, position);
            case "Rook":
                return new Rook(color, position);
            case "Knight":
                return new Knight(color, position);
            case "Bishop":
                return new Bishop(color, position);
            case "Queen":
                return new Queen(color, position);
            case "King":
                return new King(color, position);
            default:
                throw new IllegalArgumentException(
                        "Unknown piece type: " + savedPiece.getType());
        }
    }

    /** Starts and maintains the Phase 1 console input loop. */
    public void start() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("Console Chess");
        System.out.println("Enter moves such as E2 E4.");
        System.out.println("Enter quit to stop the game.");

        while (running) {
            board.display();
            System.out.print(currentTurn + " move: ");

            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("quit")) {
                running = false;
                continue;
            }

            try {
                Position[] move = InputParser.parseMove(input);
                board.movePiece(move[0], move[1], currentTurn);
                changeTurn();
            } catch (IllegalArgumentException exception) {
                System.out.println("Invalid move: " + exception.getMessage());
            }
        }

        scanner.close();
        System.out.println("Game ended.");
    }

    /** Switches to the other player's turn. */
    private void changeTurn() {
        if (currentTurn == Color.WHITE) {
            currentTurn = Color.BLACK;
        } else {
            currentTurn = Color.WHITE;
        }
    }
}