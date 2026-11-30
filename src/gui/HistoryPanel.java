package gui;

import game.Game;
import game.GameState;

import javax.swing.*;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Stack;

/**
 * Displays move history and captured pieces, and lets players undo moves.
 */
public class HistoryPanel extends JPanel {
    private final Game game;
    private final BoardPanel boardPanel;

    private final JTextArea moveHistoryArea;
    private final JTextArea capturedPiecesArea;

    private final Stack<GameState> stateHistory = new Stack<>();
    private final Stack<String> moveTextHistory = new Stack<>();
    private final Stack<String> capturedTextHistory = new Stack<>();

    public HistoryPanel(Game game, BoardPanel boardPanel) {
        this.game = game;
        this.boardPanel = boardPanel;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(260, 640));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        moveHistoryArea = new JTextArea();
        moveHistoryArea.setEditable(false);
        moveHistoryArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JScrollPane moveScroll = new JScrollPane(moveHistoryArea);
        moveScroll.setBorder(BorderFactory.createTitledBorder("Move History"));
        moveScroll.setPreferredSize(new Dimension(250, 350));

        capturedPiecesArea = new JTextArea();
        capturedPiecesArea.setEditable(false);
        capturedPiecesArea.setFont(new Font("Monospaced", Font.BOLD, 14));

        JScrollPane capturedScroll = new JScrollPane(capturedPiecesArea);
        capturedScroll.setBorder(BorderFactory.createTitledBorder("Captured Pieces"));
        capturedScroll.setPreferredSize(new Dimension(250, 150));

        JButton undoButton = new JButton("Undo Last Move");
        undoButton.setFont(new Font("Arial", Font.BOLD, 16));
        undoButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        undoButton.addActionListener(event -> undoMove());

        add(moveScroll);
        add(Box.createRigidArea(new Dimension(0, 5)));
        add(capturedScroll);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(undoButton);
    }

    /** Saves the board and logs before attempting a move. */
    public void saveCurrentState() {
        stateHistory.push(game.saveState());
        moveTextHistory.push(moveHistoryArea.getText());
        capturedTextHistory.push(capturedPiecesArea.getText());
    }

    /** Discards the snapshot saved for a rejected move. */
    public void discardLastState() {
        if (!stateHistory.isEmpty()) {
            stateHistory.pop();
            moveTextHistory.pop();
            capturedTextHistory.pop();
        }
    }

    public void logMove(String moveText) {
        moveHistoryArea.append(moveText + "\n");
    }

    public void logCapture(String captureText) {
        capturedPiecesArea.append(captureText + "\n");
    }

    private void undoMove() {
        if (stateHistory.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Nothing to undo!", "Undo", JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        boardPanel.beforeStateReplacement();

        do {
            game.loadState(stateHistory.pop());
            moveHistoryArea.setText(moveTextHistory.pop());
            capturedPiecesArea.setText(capturedTextHistory.pop());
        } while (boardPanel.isComputerTurn() && !stateHistory.isEmpty());

        boardPanel.refreshBoard();
    }

    /** Clears the logs and Undo snapshots when starting or loading a game. */
    public void clearHistory() {
        stateHistory.clear();
        moveTextHistory.clear();
        capturedTextHistory.clear();
        moveHistoryArea.setText("");
        capturedPiecesArea.setText("");
    }
}