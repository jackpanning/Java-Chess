import javax.sound.sampled.Clip;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;

public class ChessGUI {
    private final JFrame frame;
    private int width;
    private int height;
    public Chessboard chessboard;
    public SquareWrapper wrapper;
    public GameInformation gameInformation;
    public JPanel[] panels;
    public GameLogic logic;

    // Constructor
    public ChessGUI(int inputWidth, int inputHeight) {
        frame = new JFrame();
        height = inputHeight;
        width = inputWidth;
    }

    public void setUpGUI(GameLogic inputLogic) {
        frame.setLayout(new GridBagLayout());
        frame.setSize(width, height);
        frame.setTitle("PanningChess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(UIStyle.PANEL);
        this.logic = inputLogic;

        GridBagConstraints constraints = new GridBagConstraints(); //Constraints
        int i; // Reused in multiple loops so defined outside

        // On window resize, resize chessboard
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                gameInformation.resizeText();
                resizePanels();
            }
        });

        // Begin adding widgets
        // Create array of 9 panels and iterate through to define attributes
        panels = new JPanel[6];
        constraints.fill = GridBagConstraints.BOTH;
        for (i = 0; i < 6; i++) {
            panels[i] = new JPanel();
            panels[i].setLayout(new GridBagLayout());
            panels[i].setBackground(UIStyle.PANEL);
        }

        constraints.weightx = 1.0;
        constraints.weighty = 1.0;

        constraints.fill = GridBagConstraints.BOTH;

        // Add chessboard object to center panel
        chessboard = new Chessboard();
        wrapper = new SquareWrapper(chessboard);
        chessboard.updateSprites();
        panels[2].add(wrapper, constraints);

        // Add game information to center right panel
        constraints.fill = GridBagConstraints.BOTH;
        gameInformation = new GameInformation();
        panels[3].add(gameInformation, constraints);

        resizePanels();
        gameInformation.setFENText(logic.generateFEN());
        gameInformation.repaint();
        chessboard.updateSprites();
        frame.setVisible(true);
    }

    public void resizePanels() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.fill = GridBagConstraints.BOTH;

        for (int i = 0; i < 6; i++) {
            switch (i) {
                case 0, 1:
                    constraints.gridx = i;
                    constraints.gridy = 0;
                    constraints.weightx = (i == 0) ? 0.6 : 0.4;
                    constraints.weighty = 0.05;
                    constraints.fill = GridBagConstraints.BOTH;
                    break;
                case 2:
                    constraints.gridx = 0;
                    constraints.gridy = 1;
                    constraints.weightx = 0.6;
                    constraints.weighty = 0.9;
                    constraints.fill = GridBagConstraints.BOTH;
                    //panels[i].setPreferredSize(new Dimension((int) (frame.getWidth() * 0.4), (int) (frame.getHeight() * 0.1)));
                    break;
                case 3:
                    constraints.gridx = 1;
                    constraints.gridy = 1;
                    constraints.weightx = 0.4;
                    constraints.weighty = 0.9;
                    constraints.ipadx = 10;
                    constraints.fill = GridBagConstraints.BOTH;
                    //panels[i].setPreferredSize(new Dimension((int) (frame.getWidth() * 0.3), (int) (frame.getHeight() * 0.8)));
                    break;
                /*case 4:
                    constraints.gridx = 1;
                    constraints.gridy = 1;
                    constraints.weightx = 0.5;
                    constraints.weighty = 0.8;
                    panels[i].setPreferredSize(new Dimension((int) (frame.getWidth() * 0.4), (int) (frame.getHeight() * 0.8)));
                    break;
                case 5:
                    constraints.gridx = (i == 3) ? 0 : 2;
                    constraints.gridy = 1;
                    constraints.weightx = 0.3;
                    constraints.weighty = 0.8;
                    panels[i].setPreferredSize(new Dimension((int) (frame.getWidth() * 0.3), (int) (frame.getHeight() * 0.8)));
                    break;*/
                case 4, 5:
                    constraints.gridx = (i % 2 == 0) ? 0 : 1;
                    constraints.gridy = 2;
                    constraints.weightx = (i % 2 == 0) ? 0.6 : 0.4;
                    constraints.weighty = 0.05;
                    constraints.fill = GridBagConstraints.BOTH;
                    break;
            }
            frame.add(panels[i], constraints);
        }
        panels[3].setBackground(Color.WHITE);
        frame.revalidate();
        frame.repaint();
    }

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

    public class Chessboard extends JPanel {
        public ChessTile[] tiles = new ChessTile[64];
        int selectedTile = -1;

        boolean whiteBottom = true;

        String WP = "assets/w_pawn_png_shadow_128px.png";
        String WN = "assets/w_knight_png_shadow_128px.png";
        String WB = "assets/w_bishop_png_shadow_128px.png";
        String WR = "assets/w_rook_png_shadow_128px.png";
        String WQ = "assets/w_queen_png_shadow_128px.png";
        String WK = "assets/w_king_png_shadow_128px.png";

        String BP = "assets/b_pawn_png_shadow_128px.png";
        String BN = "assets/b_knight_png_shadow_128px.png";
        String BB = "assets/b_bishop_png_shadow_128px.png";
        String BR = "assets/b_rook_png_shadow_128px.png";
        String BQ = "assets/b_queen_png_shadow_128px.png";
        String BK = "assets/b_king_png_shadow_128px.png";

        public Chessboard() {
            int intPos;
            boolean color = true;
            GridBagConstraints constraints = new GridBagConstraints();
            setLayout(new GridLayout(8, 8));
            setBackground(UIStyle.PANEL);

            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    intPos = (7 - row) * 8 + col;
                    tiles[intPos] = new ChessTile(intPos);

                    constraints.gridx = col;
                    constraints.gridy = 7 - row;

                    color = !color; // Alternate color every tile
                    if (col == 0) { // Fix: Use col instead of intPos to check new row
                        color = !color;
                    }
                    tiles[intPos].setBackground(color ? new Color(238, 238, 210) : new Color(118, 150, 86));
                    add(tiles[intPos], constraints);
                }
            }
        }

        public void updateSprites() {
            for (int i = 0; i < 64; i++) {
                switch (logic.getBitboardIndex(i)) {
                    case 0:
                        tiles[i].setImage(whiteBottom ? this.WP : this.BP);
                        break;
                    case 1:
                        tiles[i].setImage(whiteBottom ? this.WN : this.BN);
                        break;
                    case 2:
                        tiles[i].setImage(whiteBottom ? this.WB : this.BB);
                        break;
                    case 3:
                        tiles[i].setImage(whiteBottom ? this.WR : this.BR);
                        break;
                    case 4:
                        tiles[i].setImage(whiteBottom ? this.WQ : this.BQ);
                        break;
                    case 5:
                        tiles[i].setImage(whiteBottom ? this.WK : this.BK);
                        break;
                    case 6:
                        tiles[i].setImage(whiteBottom ? this.BP : this.WP);
                        break;
                    case 7:
                        tiles[i].setImage(whiteBottom ? this.BN : this.WN);
                        break;
                    case 8:
                        tiles[i].setImage(whiteBottom ? this.BB : this.WB);
                        break;
                    case 9:
                        tiles[i].setImage(whiteBottom ? this.BR : this.WR);
                        break;
                    case 10:
                        tiles[i].setImage(whiteBottom ? this.BQ : this.WQ);
                        break;
                    case 11:
                        tiles[i].setImage(whiteBottom ? this.BK : this.WK);
                        break;
                    default:
                        tiles[i].setImage(null);
                }
                repaint();
            }
        }
    }

    public class ChessTile extends JPanel {
        private int index;
        private boolean isHovered = false;
        private boolean isSelected = false;
        // TODO: create animation for highlighting tiles
        private int alpha = 0; // Transparency of overlay
        private Timer animationTimer;
        // private piece;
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

                    if (isWhitePiece == isWhiteTurn) { // Check if it's the correct color's turn
                        if ((chessboard.selectedTile == -1)) { // If no piece currently selected, select this tile
                            isSelected = true;
                            chessboard.selectedTile = index;
                            chessboard.updateSprites();
                            return;
                        }
                        if (index == chessboard.selectedTile) { // Unselect tile if selected again
                            isSelected = false;
                            chessboard.selectedTile = -1;
                            chessboard.updateSprites();
                            return;
                        }
                        if (logic.getBitboardIndex(index) != -1) { // Move selection if selecting another piece
                            chessboard.tiles[chessboard.selectedTile].isSelected = false;
                            isSelected = true;
                            chessboard.selectedTile = index;
                            chessboard.updateSprites();
                            return;
                        }
                    }
                    if (chessboard.selectedTile != -1) {
                        // Attempt move if trying to move to empty square
                        logic.inputMove(logic.formatMove(chessboard.selectedTile, index));
                        chessboard.tiles[chessboard.selectedTile].isSelected = false;
                        chessboard.updateSprites();
                        chessboard.selectedTile = -1;
                    }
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
            g2.setColor(tileColor);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        public void setImage(String filepath) {
            this.image = Toolkit.getDefaultToolkit().getImage(filepath);
        }

        private void startAnimation() {
            animationTimer.stop();
        }
    }

    public class GameInformation extends JPanel {
        private JLabel playerMoveLabel;
        private JLabel advantageLabel;
        private JPanel labelPanel;
        private JPanel advantagePanel;
        private JPanel FENPanel;
        private JTextField FENLabel;
        private ClipboardCopy FENCopy;
        private ClipboardPaste FENEntry;
        private JPanel checkmatePanel;
        private JLabel checkmateLabel;

        public GameInformation() {
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            setBackground(Color.WHITE);

            // MOVE HISTORY header
            JLabel moveHistoryHeader = new JLabel("MOVE HISTORY");
            moveHistoryHeader.setFont(new Font("Futura", Font.BOLD, 14));
            moveHistoryHeader.setForeground(UIStyle.TEXT_PRIMARY);
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            gbc.insets = new Insets(5, 10, 5, 10);
            gbc.anchor = GridBagConstraints.WEST;
            add(moveHistoryHeader, gbc);

            // Moves list (you'd likely update this dynamically)
            JTextArea moveList = new JTextArea("1.    e4       e5\n2.    Nf3     Nc6\n3.    Bb5");
            moveList.setEditable(false);
            moveList.setOpaque(false);
            moveList.setFont(new Font("Futura", Font.PLAIN, 12));
            moveList.setForeground(UIStyle.TEXT_PRIMARY);
            gbc.gridy = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            //add(moveList, gbc);

            // "Advantage" label
            advantageLabel = new JLabel("Advantage", SwingConstants.LEFT);
            advantageLabel.setFont(new Font("Futura", Font.PLAIN, 11));
            advantageLabel.setForeground(UIStyle.TEXT_PRIMARY);
            gbc.gridy = 2;
            gbc.insets = new Insets(10, 10, 2, 10);
            add(advantageLabel, gbc);

            // White to move label
            playerMoveLabel = new JLabel("White to move", SwingConstants.LEFT);
            playerMoveLabel.setFont(new Font("Futura", Font.BOLD, 16));
            playerMoveLabel.setForeground(UIStyle.TEXT_PRIMARY);
            gbc.gridy = 3;
            gbc.insets = new Insets(0, 10, 10, 10);
            //add(playerMoveLabel, gbc);

            // FEN label
            JLabel fenTitle = new JLabel("FEN");
            fenTitle.setFont(new Font("Futura", Font.PLAIN, 11));
            fenTitle.setForeground(UIStyle.TEXT_PRIMARY);
            gbc.gridy = 4;
            gbc.insets = new Insets(10, 10, 2, 10);
            add(fenTitle, gbc);

            FENPanel = new JPanel(new GridBagLayout());
            FENPanel.setOpaque(false);
            GridBagConstraints fenGbc = new GridBagConstraints();

            FENLabel = new JTextField("rn...");  // truncated text, tooltip recommended
            FENLabel.setToolTipText("Full FEN string");
            FENLabel.setEditable(false);
            FENLabel.setFocusable(false);
            FENLabel.setFont(new Font("Futura", Font.PLAIN, 10));
            FENLabel.setBackground(Color.WHITE);
            fenGbc.gridx = 0;
            fenGbc.gridy = 0;
            fenGbc.gridwidth = 2;
            fenGbc.fill = GridBagConstraints.HORIZONTAL;
            fenGbc.weightx = 1.0;
            FENPanel.add(FENLabel, fenGbc);

            // Buttons: Reset and Export
            JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
            buttonPanel.setOpaque(false);
            FENCopy = new ClipboardCopy(FENLabel);
            FENEntry = new ClipboardPaste(FENLabel, logic);
            buttonPanel.add(FENCopy);
            buttonPanel.add(FENEntry);

            fenGbc.gridy = 1;
            fenGbc.gridwidth = 2;
            fenGbc.insets = new Insets(5, 0, 0, 0);
            FENPanel.add(buttonPanel, fenGbc);

            gbc.gridy = 5;
            gbc.insets = new Insets(0, 10, 10, 10);
            //add(FENPanel, gbc);

            // Checkmate panel (optional)
            checkmatePanel = new JPanel(new BorderLayout());
            checkmateLabel = new JLabel("Checkmate!", SwingConstants.CENTER);
            checkmateLabel.setFont(new Font("Futura", Font.BOLD, 12));
            checkmateLabel.setOpaque(true);
            checkmateLabel.setBackground(Color.WHITE);
            checkmatePanel.add(checkmateLabel, BorderLayout.CENTER);
            checkmatePanel.setVisible(false);
            gbc.gridy = 6;
            gbc.insets = new Insets(5, 10, 5, 10);
            add(checkmatePanel, gbc);

            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    resizeText();
                }
            });
        }

        private void setFixedSize(JComponent comp, int width, int height) {
            Dimension size = new Dimension(width, height);
            comp.setMinimumSize(size);
            comp.setPreferredSize(size);
            comp.setMaximumSize(size);
        }

        private void resizeText() {
            int panelWidth = getWidth();
            int panelHeight = getHeight();
            int newSize = Math.min(panelWidth, panelHeight) / 12; // Adjust the divisor to control the scaling
            playerMoveLabel.setFont(new Font("Futura", Font.PLAIN, newSize));
            advantageLabel.setFont(new Font("Futura", Font.PLAIN, newSize));
            FENLabel.setFont(new Font("Futura", Font.PLAIN, (int) (newSize * 0.35)));
            FENEntry.FENEntry.setFont(new Font("Futura", Font.PLAIN, (int) (newSize * 0.35)));
            checkmateLabel.setFont(new Font("Futura", Font.PLAIN, newSize));
        }

        public void setPlayerMoveText(String text) {
            playerMoveLabel.setText(text);
            playerMoveLabel.repaint();
        }

        public void setAdvantageText(int score) {
            String text = String.valueOf(score);
            if (score == 0) {
                text = "+" + text + ", Tied";
                advantageLabel.setText(text);
            } else if (score < 0) {
                text = text + ", Black advantage";
                advantageLabel.setText(text);
            } else {
                text = "+" + text + ", White advantage";
                advantageLabel.setText(text);
            }
            advantageLabel.repaint();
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

    public static class ClipboardCopy extends JPanel {
        private String text;
        private JButton copyButton;

        public ClipboardCopy(JTextField label) {
            super();
            setLayout(new BorderLayout(5, 5));
            copyButton = new JButton("Copy FEN");
            add(copyButton, BorderLayout.CENTER);

            copyButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Define what happens when the button is clicked
                    text = label.getText();
                    StringSelection stringSelection = new StringSelection(text);
                    Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                    clipboard.setContents(stringSelection, null);
                }
            });
        }
    }

    public static class ClipboardPaste extends JPanel {
        private String text;
        JTextField FENEntry;

        public ClipboardPaste(JTextField label, GameLogic logic) {
            super();
            setLayout(new BorderLayout());
            FENEntry = new JTextField();
            FENEntry.setFont(new Font("Futura", Font.PLAIN, 8));
            JButton loadButton = new JButton("Load FEN");
            add(FENEntry, BorderLayout.NORTH);
            add(loadButton, BorderLayout.CENTER);

            loadButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Define what happens when the button is clicked
                    text = FENEntry.getText();
                    //logic.loadFEN(text);
                }
            });
        }
    }

    public class UIStyle {
        public static final Color BACKGROUND = new Color(45, 45, 45);
        public static final Color PANEL = new Color(60, 60, 60);
        public static final Color BUTTON = new Color(90, 90, 90);
        public static final Color BUTTON_HOVER = new Color(110, 110, 110);
        public static final Color BORDER = new Color(70, 70, 70);
        public static final Color TEXT_PRIMARY = new Color(230, 230, 230);
        public static final Color TEXT_SECONDARY = new Color(160, 160, 160);
        public static final Color ACCENT = new Color(186, 202, 68);
        public static final Color ERROR = new Color(200, 70, 70);
    }
}