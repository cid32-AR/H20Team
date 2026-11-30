package gui;

import game.Game;
import model.Color;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * The main window for the chess game.
 */
public class ChessMainWindow extends JFrame {
    private final Game sharedGame = new Game();
    private final DisplaySettings displaySettings = new DisplaySettings();
    private final JLabel statusLabel = new JLabel();
    private final BoardPanel boardPanel;

    public ChessMainWindow() {
        setTitle("Chess Game - Phase 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        boardPanel = new BoardPanel(sharedGame);
        boardPanel.setDisplaySettings(displaySettings);

        HistoryPanel historyPanel = new HistoryPanel(sharedGame, boardPanel);
        boardPanel.setHistoryPanel(historyPanel);
        boardPanel.setStatusUpdater(this::updateStatus);

        setLayout(new BorderLayout());
        add(boardPanel, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);
        setJMenuBar(new GameMenuBar(sharedGame, boardPanel, historyPanel));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton settingsButton = new JButton("Settings");
        settingsButton.addActionListener(event -> {
            SettingsDialog dialog = new SettingsDialog(
                this,
                displaySettings,
                () -> boardPanel.setDisplaySettings(displaySettings)
            );
            dialog.setVisible(true);
        });

        toolbar.add(settingsButton);
        toolbar.add(statusLabel);
        add(toolbar, BorderLayout.NORTH);

        updateStatus();
        pack();
        setLocationRelativeTo(null);
    }

    private void updateStatus() {
        Color winner = sharedGame.getWinner();
        if (winner != null) {
            String winnerName = winner == Color.WHITE ? "White" : "Black";
            statusLabel.setText(winnerName + " wins by checkmate!");
            return;
        }

        Color turn = sharedGame.getCurrentTurn();
        String turnName = turn == Color.WHITE ? "White" : "Black";
        String status = turnName + " to move";
        if (sharedGame.isInCheck(turn)) {
            status += " — Check!";
        }
        statusLabel.setText(status);
    }

    public Game getGame() {
        return sharedGame;
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChessMainWindow window = new ChessMainWindow();
            window.setVisible(true);
        });
    }
}