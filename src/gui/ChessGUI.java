package gui;

import core.*;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Manages GUI the user interacts with if runGUI = true. Displays the central chessboard as well as
 * additional game information. Uses the Swing toolkit to create and display widgets.
 */
public class ChessGUI {
    private final JFrame frame;
    private int width;
    private int height;
    public Chessboard chessboard;
    public SquareWrapper wrapper;
    public GameInformation gameInformation;
    public JPanel[] panels;
    public GameLogic logic;
    private javax.swing.Timer updateTimer;
    private long lastUpdateBitboard = 0;

    // Constructor
    public ChessGUI(int inputWidth, int inputHeight) {
        frame = new JFrame();
        height = inputHeight;
        width = inputWidth;
    }

    /**
     * Initializes and configures GUI.
     * @param inputLogic
     */
    public void setUpGUI(GameLogic inputLogic) {
        this.logic = inputLogic;
        GridBagConstraints gbc = new GridBagConstraints();
        int i; // Reused in multiple loops so defined outside

        // On window resize, resize chessboard
        frame.setLayout(new GridBagLayout());
        frame.setSize(width, height);
        frame.setTitle("PanningChess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(UIStyle.PANEL);
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                resizePanels();
            }
        });

        // --- Begin adding widgets ---
        // Create array of 2 panels and iterate through to define attributes
        panels = new JPanel[2];
        gbc.fill = GridBagConstraints.BOTH;
        for (i = 0; i < 2; i++) {
            panels[i] = new JPanel();
            panels[i].setLayout(new GridBagLayout());
            panels[i].setBackground(UIStyle.PANEL);
        }

        // Add chessboard object to center panel
        chessboard = new Chessboard();
        wrapper = new SquareWrapper(chessboard);
        chessboard.updateSprites();
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        panels[0].add(wrapper, gbc);

        // Add game information to center right panel
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gameInformation = new GameInformation();
        panels[1].add(gameInformation, gbc);

        // Display window
        startUpdateListener();
        updateGUI();
        frame.setVisible(true);
    }

    /**
     * Updates GUI to current game state. Recalculates inner panel sizes, updates information on the game,
     * updates sprites of chessboard, and resets move history.
     */
    public void updateGUI() {
        resizePanels();
        gameInformation.setFENText(logic.generateFEN());
        if (logic.gameActive) {
            gameInformation.setPlayerMoveText(logic.whiteToMove ? "White to move" : "Black to move");
        } else {
            gameInformation.setPlayerMoveText(logic.whiteCheck ? "Black win" : "White win");
        }

        gameInformation.setAdvantageText(logic.calculateScore());
        gameInformation.repaint();
        chessboard.updateSprites();
        gameInformation.history.clearHistory();
        for (int i = 0; i < logic.moveHistory.size(); i++) {
            gameInformation.history.addMove(logic.moveHistory.get(i), (logic.moveHistory.get(i)._piece < 6),
                                            (i / 2 + 1));
        }
    }

    /**
     * Recalculates size of inner panels. First panel contains chessboard, second panel contains game information.
     */
    public void resizePanels() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        for (int i = 0; i < 2; i++) {
            switch (i) {
                case 0:
                    gbc.gridx = 0;
                    gbc.gridy = 0;
                    gbc.weightx = 1.0;
                    gbc.weighty = 0.9;
                    gbc.insets = new Insets(20, 20, 20, 10);
                    break;
                case 1:
                    gbc.gridx = 1;
                    gbc.gridy = 0;
                    gbc.weightx = 0.1;
                    gbc.weighty = 0.9;
                    gbc.insets = new Insets(20, 10, 20, 20);
                    break;
            }
            frame.add(panels[i], gbc);
        }
        frame.revalidate();
        frame.repaint();
    }

    /**
     * Begins timer of update listener, checks every 100 milliseconds for a change in chessboard and updates GUI if so.
     */
    public void startUpdateListener() {
        updateTimer = new javax.swing.Timer(100, e -> {
            long current = logic.getBitboard(14);
            if (current != lastUpdateBitboard) {
                lastUpdateBitboard = current;
                updateGUI();
            }
        });
        updateTimer.start();
    }

    /**
     * Contains the chessboard seen in the GUI. This wrapper manages the smaller Chessboard widget, ensuring the
     * 1:1 aspect ratio desired for a square chessboard.
     */
    public class SquareWrapper extends JPanel {
        private final Chessboard board;

        public SquareWrapper(Chessboard board) {
            this.board = board;
            setLayout(null);
            setBackground(UIStyle.PANEL);
            add(board);
        }

        @Override
        public void doLayout() {
            int size = Math.min(getWidth(), getHeight());
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            board.setBounds(x, y, size, size);
        }
    }

    /**
     * Central chessboard class. Contains an array of tiles, each of which correspond to a tile on the displayed board.
     * Tracks assets, initializes tile array, handles updates to sprites following a game state change.
     */
    public class Chessboard extends JPanel {
        public ChessTile[] tiles = new ChessTile[64];
        int selectedTile = -1;
        private long lastUpdateBitboard = 0;
        boolean whiteBottom = true;
        private final String[] whitePieceImagePaths = new String[6];
        private final String[] blackPieceImagePaths = new String[6];

        public Chessboard() {
            int intPos;
            boolean color = true;
            GridBagConstraints gbc = new GridBagConstraints();
            setLayout(new GridLayout(8, 8));
            setBackground(UIStyle.PANEL);

            whitePieceImagePaths[0] = "gui/assets/w_pawn_png_shadow_128px.png";
            whitePieceImagePaths[1] = "gui/assets/w_knight_png_shadow_128px.png";
            whitePieceImagePaths[2] = "gui/assets/w_bishop_png_shadow_128px.png";
            whitePieceImagePaths[3] = "gui/assets/w_rook_png_shadow_128px.png";
            whitePieceImagePaths[4] = "gui/assets/w_queen_png_shadow_128px.png";
            whitePieceImagePaths[5] = "gui/assets/w_king_png_shadow_128px.png";

            blackPieceImagePaths[0] = "gui/assets/b_pawn_png_shadow_128px.png";
            blackPieceImagePaths[1] = "gui/assets/b_knight_png_shadow_128px.png";
            blackPieceImagePaths[2] = "gui/assets/b_bishop_png_shadow_128px.png";
            blackPieceImagePaths[3] = "gui/assets/b_rook_png_shadow_128px.png";
            blackPieceImagePaths[4] = "gui/assets/b_queen_png_shadow_128px.png";
            blackPieceImagePaths[5] = "gui/assets/b_king_png_shadow_128px.png";

            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    // Determine 0-63 position of tile
                    intPos = (7 - row) * 8 + col;
                    tiles[intPos] = new ChessTile(intPos);

                    color = !color; // Alternate color every tile
                    if (col == 0) { // Alternate every 8 tiles to get checkerboard
                        color = !color;
                    }

                    gbc.gridx = col;
                    gbc.gridy = 7 - row;
                    tiles[intPos].setBackground(color ? UIStyle.TILE1 : UIStyle.TILE2);
                    add(tiles[intPos], gbc);
                }
            }
        }

        /**
         * Used to update sprites on Chessboard following a change in the game state.
         */
        public void updateSprites() {
            for (int i = 0; i < 64; i++) {
                int pieceIndex = logic.getBitboardIndex(i);

                String imagePath = null;
                if (pieceIndex != -1) { // If there's a piece on the tile
                    int pieceType = pieceIndex % 6; // Get the piece type (0=Pawn, 1=Knight, ..., 5=King)
                    boolean isWhite = pieceIndex < 6;

                    if (whiteBottom) {
                        imagePath = isWhite ? whitePieceImagePaths[pieceType] : blackPieceImagePaths[pieceType];
                    } else {
                        imagePath = isWhite ? blackPieceImagePaths[pieceType] : whitePieceImagePaths[pieceType];
                    }
                }
                tiles[i].setImage(imagePath);
            }
            repaint(); // Only call after all sprites update
        }
    }

    /**
     * Determines behavior of each individual tile contained in the parent Chessboard.
     * Contains listeners for highlighting, logic to track move input, and
     */
    public class ChessTile extends JPanel {
        private int index;
        private boolean isHovered = false;
        private boolean isSelected = false;
        public Image image;

        public ChessTile(int index) {
            this.index = index;
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (logic.getBitboardIndex(index) == -1 && chessboard.selectedTile == -1) {
                        return; // If the square selected is empty and we haven't already selected a piece, return
                    }

                    int pieceBoard = logic.getBitboardIndex(index);
                    boolean isWhiteTurn = logic.whiteToMove;
                    boolean isWhitePiece = (pieceBoard >= 0 && pieceBoard < 6);

                    if (chessboard.selectedTile == -1) {
                        if (isWhitePiece) {
                            // Select the clicked piece
                            isSelected = true;
                            chessboard.selectedTile = index;
                            chessboard.updateSprites();
                        }
                        // If it's an empty square or an opponent's piece, do nothing (no selection occurs)
                        return; // Exit after handling selection or doing nothing
                    }

                    // --- Scenario 2: A piece is currently selected (chessboard.selectedTile != -1) ---

                    // Option A: Clicked on the *already selected* piece to unselect it
                    if (index == chessboard.selectedTile) {
                        isSelected = false; // This tile is no longer selected
                        chessboard.selectedTile = -1; // No tile is selected globally
                        chessboard.updateSprites();
                        return; // Exit
                    }

                    // Option B: Clicked on *another* piece of the *current player's* color
                    // This implies changing the selection from one piece to another of the same color
                    if (isWhitePiece) {
                        chessboard.tiles[chessboard.selectedTile].isSelected = false; // Unselect the old tile
                        isSelected = true; // Select the new tile
                        chessboard.selectedTile = index; // Update the global selected tile
                        chessboard.updateSprites();
                        return; // Exit
                    }

                    // Option C: Clicked on an empty square or an opponent's piece
                    // This implies attempting a move from the 'chessboard.selectedTile' to 'index'
                    // This part should be handled asynchronously to avoid blocking the UI
                    SwingUtilities.invokeLater(() -> {
                        // Attempt the move
                        boolean moveSuccessful = logic.inputMove(GameLogic.formatMove(chessboard.selectedTile, index));

                        // Note: The comment says "inputMove now includes logic.checkBotMove()".
                        // This means the bitboard will change, and the updateTimer will eventually
                        // call updateGUI(), which in turn calls chessboard.updateSprites().
                        // So, explicitly calling updateSprites() here might be redundant if the timer
                        // is very responsive, but it's good for immediate feedback after human move.

                        // Always reset selection regardless of move success for cleaner UX
                        // Ensure the previously selected tile (if it still exists in the tiles array) is unselected
                        if (chessboard.selectedTile != -1 && chessboard.selectedTile < 64) { // Basic bounds check
                            chessboard.tiles[chessboard.selectedTile].isSelected = false;
                        }

                        // The timer will eventually call updateGUI() and updateSprites() when bitboard changes.
                        // However, a direct call here ensures immediate visual feedback for the human player's
                        // attempted move, even if it's invalid (e.g., to clear the selection).
                        chessboard.updateSprites();
                        chessboard.selectedTile = -1; // Reset selection
                    });
                }
            });
        }

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            Color tileColor = new Color(255, 255, 255, 0);

            if (image != null) {
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
            if ((logic.getBitboardIndex(index) == 5 && logic.whiteCheck) || (logic.getBitboardIndex(index) == 11 && logic.blackCheck)) {
                tileColor = new Color(255, 0, 0, 80); // King check
            }
            if (isSelected) {
                tileColor = new Color(180, 0, 180, 80); // Yellow with 80/255 transparency
            }
            if (!isSelected && isHovered && image == null && chessboard.selectedTile != -1) {
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
            // If hovered, draw a semi-transparent overlay
            if (isHovered && !isSelected) {
                tileColor = new Color(255, 255, 0, 80); // Yellow with 80/255 transparency
            }
            if (!logic.gameActive) {
                if (logic.getBitboardIndex(index) == 5) { tileColor = logic.whiteCheck ?
                        new Color(180, 0, 0, 80) : new Color(0, 180, 0, 80); }
                if (logic.getBitboardIndex(index) == 11) { tileColor = logic.whiteCheck ?
                        new Color(0, 180, 0, 80) : new Color(180, 0, 0, 80); }
            }
            g2.setColor(tileColor);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        public void setImage(String filepath) {
            this.image = Toolkit.getDefaultToolkit().getImage(filepath);
        }
    }

    public class GameInformation extends JPanel {
        private JPanel moveHistory;
        private MoveHistory history;
        private JTextArea moveList;
        private JPanel moveInfo;
        private JLabel playerMoveLabel;
        private JLabel advantageLabel;
        private JLabel scoreLabel;
        private JPanel labelPanel;
        private JPanel advantagePanel;
        private JPanel FENPanel;
        private JTextField FENLabel;
        private ClipboardCopy FENCopy;
        private ResetBoard ResetButton;
        private JPanel checkmatePanel;
        private JLabel checkmateLabel;

        public GameInformation() {
            setLayout(new GridBagLayout());
            GridBagConstraints gbc;
            setBackground(UIStyle.BACKGROUND);

            // Move history panel
            moveHistory = new JPanel();
            moveHistory.setLayout(new GridBagLayout());
            moveHistory.setBackground(UIStyle.BACKGROUND);
            JLabel moveHistoryHeader = new JLabel("Move History");
            moveHistoryHeader.setFont(new Font("Futura", Font.PLAIN, 20));
            moveHistoryHeader.setForeground(UIStyle.TEXT_SECONDARY);
                gbc = new GridBagConstraints();
                gbc.weightx = 1.0;
                gbc.weighty = 0;
                gbc.gridx = 0;
                gbc.gridy = 0;
                gbc.gridwidth = 1;
                gbc.fill = GridBagConstraints.BOTH;
                gbc.anchor = GridBagConstraints.WEST;
                gbc.insets = new Insets(0, 0, 0, 0);
                moveHistory.add(moveHistoryHeader, gbc);
                history = new MoveHistory();

                gbc.gridy = 1;
                gbc.fill = GridBagConstraints.BOTH;
                gbc.anchor = GridBagConstraints.NORTHWEST;
                gbc.weighty = 1.0;
                moveHistory.add(history, gbc);

                gbc = new GridBagConstraints();
                gbc.insets = new Insets(5, 10, 0, 10);
                gbc.gridwidth = 1;
                gbc.gridx = 0;
                gbc.gridy = 0;
                gbc.fill = GridBagConstraints.BOTH;
                gbc.weightx = 1.0;
                gbc.weighty = 1.0;
                add(moveHistory, gbc);

            // Move information panel
            moveInfo = new JPanel();
            moveInfo.setLayout(new GridBagLayout());
            moveInfo.setBackground(UIStyle.BACKGROUND);
            moveInfo.setOpaque(false);
            moveInfo.setLayout(new GridBagLayout());

                advantageLabel = new JLabel("ADVANTAGE: ");
                advantageLabel.setFont(new Font("Futura", Font.PLAIN, 16));
                advantageLabel.setForeground(UIStyle.TEXT_SECONDARY);
                gbc = new GridBagConstraints();
                gbc.gridx = 0;
                gbc.gridy = 0;
                gbc.weightx = 0;
                gbc.fill = GridBagConstraints.NONE;
                gbc.insets = new Insets(0, 0, 0, 0);
                moveInfo.add(advantageLabel, gbc);

                scoreLabel = new JLabel("0");
                scoreLabel.setFont(new Font("Futura", Font.BOLD, 18));
                scoreLabel.setForeground(UIStyle.TEXT_PRIMARY);
                scoreLabel.setMinimumSize(new Dimension(50, 20));
                scoreLabel.setPreferredSize(new Dimension(50, 20));
                scoreLabel.setMaximumSize(new Dimension(50, 20));
                gbc = new GridBagConstraints();
                gbc.gridx = 1;
                gbc.weightx = 0.3;
                gbc.fill = GridBagConstraints.NONE;
                moveInfo.add(scoreLabel, gbc);

                JPanel spacer = new JPanel();
                spacer.setOpaque(false);
                gbc = new GridBagConstraints();
                gbc.gridx = 2;
                gbc.weightx = 0.7;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                moveInfo.add(spacer, gbc);

                playerMoveLabel = new JLabel("White to move");
                playerMoveLabel.setFont(new Font("Futura", Font.BOLD, 16));
                playerMoveLabel.setForeground(UIStyle.TEXT_PRIMARY);
                gbc = new GridBagConstraints();
                gbc.gridx = 3;
                gbc.weightx = 0;
                moveInfo.add(playerMoveLabel, gbc);

                gbc = new GridBagConstraints();
                gbc.gridwidth = 2;
                gbc.insets = new Insets(5, 10, 0, 10);
                gbc.gridx = 0;
                gbc.gridy = 1;
                gbc.weightx = 1.0;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                add(moveInfo, gbc);

            // FEN label
            FENPanel = new JPanel(new GridBagLayout());
            FENPanel.setOpaque(false);
            gbc = new GridBagConstraints();

                FENLabel = new JTextField("rn...");
                FENLabel.setEditable(false);
                FENLabel.setFocusable(false);
                FENLabel.setFont(new Font("Futura", Font.PLAIN, 8));
                FENLabel.setBorder(new CompoundBorder(new LineBorder(UIStyle.PANEL, 2),
                        new LineBorder(UIStyle.BORDER, 2)));
                FENLabel.setBackground(UIStyle.BACKGROUND);
                FENLabel.setForeground(UIStyle.TEXT_SECONDARY);
                FENLabel.setHorizontalAlignment(SwingConstants.CENTER);
                gbc.gridx = 0;
                gbc.gridy = 0;
                gbc.gridwidth = 1;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.weightx = 1.0;
                gbc.insets = new Insets(0, 0, 5, 0);
                FENLabel.setPreferredSize(new Dimension(0, 40));
                FENLabel.setMaximumSize(new Dimension((int) (getWidth() * 0.8), 40));
                FENPanel.add(FENLabel, gbc);

                JPanel buttonsPanel = new JPanel(new GridLayout(1, 2, 10, 0));
                buttonsPanel.setOpaque(false);
                FENCopy = new ClipboardCopy(FENLabel);
                ResetButton = new ResetBoard(logic);
                buttonsPanel.setPreferredSize(new Dimension(FENLabel.getPreferredSize().width, 50));
                buttonsPanel.add(FENCopy);
                buttonsPanel.add(ResetButton);
                gbc.gridy = 1;
                gbc.gridwidth = 2;
                FENPanel.add(buttonsPanel, gbc);

                gbc = new GridBagConstraints();
                gbc.gridwidth = 2;
                gbc.insets = new Insets(0, 10, 5, 10);
                gbc.gridx = 0;
                gbc.gridy = 2;
                gbc.weightx = 1.0;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                add(FENPanel, gbc);
        }

        public void setPlayerMoveText(String text) {
            playerMoveLabel.setText(text);
            playerMoveLabel.repaint();
        }

        public void setAdvantageText(int score) {
            String text = String.valueOf(score);
            if (score <= 0) {
                scoreLabel.setText(text);
            } else {
                text = "+" + text;
                scoreLabel.setText(text);
            }
            scoreLabel.repaint();
        }

        public void setFENText(String text) {
            FENLabel.setText(text);
            FENLabel.repaint();
        }

        public void setCheckmateText(String text) {
            checkmateLabel.setText(text);
            checkmateLabel.repaint();
        }
    }

    public class MoveHistory extends JScrollPane {
        private final JPanel gridPanel;
        private int moveCount = 0;

        public MoveHistory() {
            gridPanel = new JPanel(new GridBagLayout());
            gridPanel.setBackground(UIStyle.BACKGROUND);
            gridPanel.setBorder(new LineBorder(UIStyle.BORDER, 2));

            setViewportView(gridPanel);
            setBorder(null);
            setVerticalScrollBarPolicy(VERTICAL_SCROLLBAR_ALWAYS);
            setHorizontalScrollBarPolicy(HORIZONTAL_SCROLLBAR_NEVER);
            getVerticalScrollBar().setUnitIncrement(16);
            getVerticalScrollBar().setUI(new CustomScrollBarUI());
            clearHistory();
        }

        public void clearHistory() {
            gridPanel.removeAll();
            moveCount = 0;
            gridPanel.revalidate();
            gridPanel.repaint();

            // Horizontal glue
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 5, 0, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;
            gbc.weightx = 1.0;
            gridPanel.add(Box.createHorizontalGlue(), gbc);

            // White player
            JLabel whiteLabel = new JLabel("White");
            styleLabel(whiteLabel, UIStyle.TEXT_SECONDARY, UIStyle.BACKGROUND);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.NORTHEAST;
            gbc.weightx = 2.0;
            gbc.gridy = 0;
            gbc.gridx = 1;
            gridPanel.add(whiteLabel, gbc);

            // Black player
            JLabel blackLabel = new JLabel("Black");
            styleLabel(blackLabel, UIStyle.TEXT_SECONDARY, UIStyle.BACKGROUND);
            gbc.gridx = 2;
            gridPanel.add(blackLabel, gbc);

            // Vertical glue
            gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 9999;
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.VERTICAL;
            gridPanel.add(Box.createVerticalGlue(), gbc);

            gridPanel.revalidate();
            gridPanel.repaint();
        }

        public void addMove(Move move, boolean isWhiteTurn, int row) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = row;
            gbc.insets = new Insets(0, 5, 0, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Move number
            gbc.gridx = 0;
            gbc.weightx = 1.0;
            JLabel moveLabel = new JLabel(Integer.toString(moveCount + 1));
            styleLabel(moveLabel, UIStyle.TEXT_SECONDARY, UIStyle.BACKGROUND);
            gridPanel.add(moveLabel, gbc);

            gbc.gridx = isWhiteTurn ? 1 : 2;
            gbc.weightx = 2.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            JLabel positionLabel = new JLabel(GameLogic.getPositionString(move._from) + "/"
                    + GameLogic.getPositionString(move._to));
            styleLabel(positionLabel, UIStyle.TEXT_PRIMARY, UIStyle.BACKGROUND);
            gridPanel.add(positionLabel, gbc);

            if (!isWhiteTurn) { moveCount++; }
            revalidate();
            repaint();
        }

        private void styleLabel(JLabel label, Color foreground, Color background) {
            label.setFont(new Font("Futura", Font.PLAIN, 16));
            label.setForeground(foreground);
            label.setBackground(background);
            label.setOpaque(true);
        }

        private static class CustomScrollBarUI extends BasicScrollBarUI {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(140, 140, 140);
                this.trackColor = new Color(40, 40, 40);
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(thumbColor);
                g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, 10, 10);
                g2.dispose();
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                button.setVisible(false);
                return button;
            }
        }
    }

    public static class ClipboardCopy extends JPanel {
        private String text;
        private JButton copyButton;

        public ClipboardCopy(JTextField label) {
            super();
            setLayout(new BorderLayout(5, 5));
            copyButton = new JButton("Copy FEN");
            copyButton.setFont(new Font("Futura", Font.PLAIN, 18));
            copyButton.setBorderPainted(true); // optional, removes border
            copyButton.setOpaque(true);
            copyButton.setBorder(new CompoundBorder(new LineBorder(UIStyle.PANEL, 2),
                    new LineBorder(UIStyle.BORDER, 2)));
            copyButton.setForeground(UIStyle.TEXT_PRIMARY);
            copyButton.setBackground(UIStyle.BUTTON);
            add(copyButton, BorderLayout.CENTER);

            copyButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    copyButton.setBackground(UIStyle.BUTTON_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    copyButton.setBackground(UIStyle.BUTTON);
                }
            });
            copyButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Define what happens when the button is clicked
                    text = label.getText();
                    StringSelection stringSelection = new StringSelection(text);
                    Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                    clipboard.setContents(stringSelection, null);
                    copyButton.setText("Copied!");

                    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
                    scheduler.schedule(() -> copyButton.setText("Copy FEN"), 1, TimeUnit.SECONDS);
                    scheduler.shutdown();
                }
            });
        }
    }

    public class ResetBoard extends JPanel {
        private String text;
        JButton resetButton;

        public ResetBoard(GameLogic logic) {
            super();
            setBackground(UIStyle.BACKGROUND);
            setLayout(new BorderLayout());
            resetButton = new JButton("Reset Game");
            resetButton.setFont(new Font("Futura", Font.PLAIN, 18));
            resetButton.setBorderPainted(true); // optional, removes border
            resetButton.setOpaque(true);
            resetButton.setBorder(new CompoundBorder(new LineBorder(UIStyle.PANEL, 2),
                    new LineBorder(UIStyle.BORDER, 2)));
            resetButton.setForeground(UIStyle.TEXT_PRIMARY);
            resetButton.setBackground(UIStyle.BUTTON);
            add(resetButton, BorderLayout.CENTER);

            resetButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    resetButton.setBackground(UIStyle.BUTTON_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    resetButton.setBackground(UIStyle.BUTTON);
                }
            });
            resetButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    logic.resetBoard();
                    logic.checkBotMove();
                    chessboard.updateSprites();
                    gameInformation.history.clearHistory();
                    gameInformation.scoreLabel.setText("0");
                    gameInformation.FENLabel.setText(logic.generateFEN());
                    resetButton.setText("Reset!");

                    ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
                    scheduler.schedule(() -> resetButton.setText("Reset Game"), 1, TimeUnit.SECONDS);
                    scheduler.shutdown();
                }
            });
        }
    }

    public class UIStyle {
        public static final Color BACKGROUND = new Color(45, 45, 45);
        public static final Color PANEL = new Color(60, 60, 60);
        public static final Color BUTTON = new Color(90, 90, 90);
        public static final Color BUTTON_HOVER = new Color(110, 110, 110);
        public static final Color BORDER = new Color(120,120,120);
        public static final Color TEXT_PRIMARY = new Color(230, 230, 230);
        public static final Color TEXT_SECONDARY = new Color(160, 160, 160);
        public static final Color ACCENT = new Color(186, 202, 68);
        public static final Color ERROR = new Color(200, 70, 70);
        public static final Color TILE1 = new Color(238, 238, 210);
        public static final Color TILE2 = new Color(118, 150, 86);
    }
}