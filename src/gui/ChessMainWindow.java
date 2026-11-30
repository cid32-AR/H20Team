package gui;

import ai.ChessAI;
import game.ChessMove;
import game.Game;
import game.GameState;
import model.Color;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.concurrent.ExecutionException;

/**
 * The main window for the chess game.
 */
public class ChessMainWindow extends JFrame {
    private final Game sharedGame = new Game();
    private final DisplaySettings displaySettings = new DisplaySettings();
    private final JLabel statusLabel = new JLabel();
    private final BoardPanel boardPanel;
    private final HistoryPanel historyPanel;

    private boolean computerMode;
    private SwingWorker<ChessMove, Void> computerWorker;

    public ChessMainWindow() {
        setTitle("Chess Game - Phase 3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        boardPanel = new BoardPanel(sharedGame);
        boardPanel.setDisplaySettings(displaySettings);

        historyPanel = new HistoryPanel(sharedGame, boardPanel);
        boardPanel.setHistoryPanel(historyPanel);
        boardPanel.setStatusUpdater(this::updateStatus);
        boardPanel.setComputerTurnCheck(this::isComputerTurn);
        boardPanel.setBeforeStateReplacement(this::cancelComputerMove);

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

        JComboBox<String> modeSelector = new JComboBox<>(
            new String[] {"Local Two Player", "Play vs Computer"}
        );
        modeSelector.addActionListener(event -> changeMode(modeSelector.getSelectedIndex() == 1));

        toolbar.add(settingsButton);
        toolbar.add(modeSelector);
        toolbar.add(statusLabel);
        add(toolbar, BorderLayout.NORTH);

        updateStatus();
        pack();
        setLocationRelativeTo(null);
    }

    private void changeMode(boolean playAgainstComputer) {
        if (computerMode == playAgainstComputer) {
            return;
        }

        cancelComputerMove();
        computerMode = playAgainstComputer;
        sharedGame.reset();
        historyPanel.clearHistory();
        boardPanel.refreshBoard();
    }

    private boolean isComputerTurn() {
        return computerMode
            && sharedGame.getWinner() == null
            && sharedGame.getCurrentTurn() == Color.BLACK;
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
        String status = isComputerTurn() ? "Computer thinking…" : turnName + " to move";
        if (sharedGame.isInCheck(turn)) {
            status += " — Check!";
        }
        statusLabel.setText(status);

        if (isComputerTurn() && computerWorker == null) {
            startComputerMove();
        }
    }

    private void startComputerMove() {
        GameState snapshot = sharedGame.saveState();

        computerWorker = new SwingWorker<ChessMove, Void>() {
            @Override
            protected ChessMove doInBackground() {
                return ChessAI.chooseMove(snapshot);
            }

            @Override
            protected void done() {
                if (computerWorker != this) {
                    return;
                }
                computerWorker = null;

                if (isCancelled() || !isComputerTurn()) {
                    return;
                }

                try {
                    ChessMove move = get();
                    if (move == null) {
                        statusLabel.setText("Computer has no legal move");
                    } else if (!boardPanel.playComputerMove(move.getFrom(), move.getTo())) {
                        statusLabel.setText("Computer move was rejected");
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    statusLabel.setText("Computer move interrupted");
                } catch (ExecutionException exception) {
                    statusLabel.setText("Computer could not make a move");
                }
            }
        };

        computerWorker.execute();
    }

    private void cancelComputerMove() {
        SwingWorker<ChessMove, Void> previousWorker = computerWorker;
        computerWorker = null;
        if (previousWorker != null) {
            previousWorker.cancel(true);
        }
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