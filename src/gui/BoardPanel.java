package gui;

import game.Game;
import game.MoveResult;
import model.Color;
import model.Position;
import pieces.Piece;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.util.function.BooleanSupplier;

/**
 * Draws the chess board and sends human and computer moves to the game.
 */
public class BoardPanel extends JPanel {
    private static final int BOARD_SIZE = 8;

    private final Game game;
    private HistoryPanel historyPanel;
    private Runnable statusUpdater = () -> {};
    private BooleanSupplier computerTurnCheck = () -> false;
    private Runnable beforeStateReplacement = () -> {};
    private Position selectedSource;

    private int squareSize = 80;
    private java.awt.Color lightSquareColor = new java.awt.Color(240, 217, 181);
    private java.awt.Color darkSquareColor = new java.awt.Color(181, 136, 99);
    private DisplaySettings displaySettings = new DisplaySettings();

    public BoardPanel(Game game) {
        this.game = game;
        setPreferredSize(new Dimension(squareSize * BOARD_SIZE, squareSize * BOARD_SIZE));
        setupMouseListeners();
    }

    public void setHistoryPanel(HistoryPanel historyPanel) {
        this.historyPanel = historyPanel;
    }

    public void setStatusUpdater(Runnable statusUpdater) {
        this.statusUpdater = statusUpdater;
    }

    void setComputerTurnCheck(BooleanSupplier computerTurnCheck) {
        this.computerTurnCheck = computerTurnCheck;
    }

    void setBeforeStateReplacement(Runnable beforeStateReplacement) {
        this.beforeStateReplacement = beforeStateReplacement;
    }

    void beforeStateReplacement() {
        beforeStateReplacement.run();
    }

    boolean isComputerTurn() {
        return computerTurnCheck.getAsBoolean();
    }

    boolean playComputerMove(Position from, Position to) {
        return isComputerTurn() && handleMove(from, to);
    }

    public void setBoardColors(java.awt.Color light, java.awt.Color dark) {
        lightSquareColor = light;
        darkSquareColor = dark;
        refreshBoard();
    }

    public void setBoardSize(int newSquareSize) {
        squareSize = newSquareSize;
        int boardSize = squareSize * BOARD_SIZE;
        setPreferredSize(new Dimension(boardSize, boardSize));

        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.pack();
            window.setLocationRelativeTo(null);
        }

        refreshBoard();
    }

    public void setDisplaySettings(DisplaySettings settings) {
        if (settings == null) {
            throw new IllegalArgumentException("Display settings cannot be null.");
        }

        displaySettings = settings;
        setBoardColors(settings.getLightSquareColor(), settings.getDarkSquareColor());
        setBoardSize(settings.getSquareSize());
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D boardGraphics = (Graphics2D) graphics.create();

        try {
            for (int row = 0; row < BOARD_SIZE; row++) {
                for (int column = 0; column < BOARD_SIZE; column++) {
                    int x = column * squareSize;
                    int y = row * squareSize;

                    boardGraphics.setColor(
                        (row + column) % 2 == 0 ? lightSquareColor : darkSquareColor
                    );
                    boardGraphics.fillRect(x, y, squareSize, squareSize);

                    Position position = new Position(BOARD_SIZE - 1 - row, column);
                    Piece piece = game.getPiece(position);
                    if (piece != null) {
                        drawPiece(boardGraphics, piece, x, y);
                    }
                }
            }
        } finally {
            boardGraphics.dispose();
        }
    }

    private void drawPiece(Graphics2D graphics, Piece piece, int x, int y) {
        String symbol = displaySettings.displayPiece(piece.getSymbol());
        int fontSize = displaySettings.getPieceStyle() == DisplaySettings.PieceStyle.TEXT
            ? Math.max(14, squareSize / 3)
            : (int) (squareSize * 0.75);
        graphics.setFont(new Font("Serif", Font.BOLD, fontSize));

        FontMetrics metrics = graphics.getFontMetrics();
        int xOffset = (squareSize - metrics.stringWidth(symbol)) / 2;
        int yOffset = (squareSize + metrics.getAscent()) / 2 - 5;

        boolean whitePiece = piece.getColor() == Color.WHITE;
        java.awt.Color fillColor = whitePiece ? java.awt.Color.WHITE : java.awt.Color.BLACK;
        java.awt.Color outlineColor = whitePiece ? java.awt.Color.BLACK : java.awt.Color.WHITE;

        TextLayout layout = new TextLayout(symbol, graphics.getFont(), graphics.getFontRenderContext());
        Shape shape = layout.getOutline(
            AffineTransform.getTranslateInstance(x + xOffset, y + yOffset)
        );

        Stroke originalStroke = graphics.getStroke();
        graphics.setColor(outlineColor);
        graphics.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        graphics.draw(shape);
        graphics.setColor(fillColor);
        graphics.fill(shape);
        graphics.setStroke(originalStroke);
    }

    private void setupMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (game.getWinner() == null && !isComputerTurn() && selectedSource == null) {
                    selectedSource = positionAt(event);
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (selectedSource == null || isComputerTurn()) {
                    selectedSource = null;
                    return;
                }

                Position destination = positionAt(event);
                if (destination == null) {
                    selectedSource = null;
                    return;
                }

                if (selectedSource.getRow() == destination.getRow()
                        && selectedSource.getColumn() == destination.getColumn()) {
                    return;
                }

                Position source = selectedSource;
                selectedSource = null;
                handleMove(source, destination);
            }
        });
    }

    private Position positionAt(MouseEvent event) {
        int boardSize = squareSize * BOARD_SIZE;
        int x = event.getX();
        int y = event.getY();
        if (x < 0 || x >= boardSize || y < 0 || y >= boardSize) {
            return null;
        }

        return new Position(BOARD_SIZE - 1 - y / squareSize, x / squareSize);
    }

    private boolean handleMove(Position from, Position to) {
        if (game.getWinner() != null) {
            return false;
        }

        Piece movingPiece = game.getPiece(from);
        if (movingPiece == null) {
            return false;
        }
        Piece targetPiece = game.getPiece(to);

        String moveText = movingPiece.getColor() + " " + movingPiece.getClass().getSimpleName()
            + " (" + from.getRow() + "," + from.getColumn() + ") -> ("
            + to.getRow() + "," + to.getColumn() + ")";

        if (historyPanel != null) {
            historyPanel.saveCurrentState();
        }

        MoveResult result = game.move(from, to);
        if (result != MoveResult.MOVED && result != MoveResult.CAPTURED) {
            if (historyPanel != null) {
                historyPanel.discardLastState();
            }
            return false;
        }

        if (historyPanel != null) {
            historyPanel.logMove(moveText);
            if (result == MoveResult.CAPTURED && targetPiece != null) {
                historyPanel.logCapture(
                    targetPiece.getColor() + " " + targetPiece.getClass().getSimpleName()
                );
            }
        }

        refreshBoard();

        Color winner = game.getWinner();
        if (winner != null) {
            String winnerName = winner == Color.WHITE ? "White" : "Black";
            JOptionPane.showMessageDialog(
                this,
                winnerName + " wins by checkmate!",
                "Game Over",
                JOptionPane.INFORMATION_MESSAGE
            );
        }

        return true;
    }

    public void refreshBoard() {
        selectedSource = null;
        statusUpdater.run();
        revalidate();
        repaint();
    }
}