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
    private GameLogic logic;
    public Chessboard chessboard;
    public GameInformation gameInformation;
    public JPanel[] panels;

    // Constructor
    public ChessGUI(int inputWidth, int inputHeight) {
        frame = new JFrame();
        height = inputHeight;
        width = inputWidth;
    }

    public void setUpGUI(GameLogic inputLogic) {
        frame.setLayout(new GridBagLayout());
        frame.setSize(width, height);
        frame.setTitle("Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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
        panels = new JPanel[9];
        constraints.fill = GridBagConstraints.BOTH;
        for (i = 0; i < 9; i++) {
            panels[i] = new JPanel();
            panels[i].setLayout(new GridBagLayout());
            panels[i].setBackground(Color.BLACK);
        }

        constraints.weightx = 1.0;
        constraints.weighty = 1.0;

        constraints.fill = GridBagConstraints.NONE;

        // Add chessboard object to center panel
        chessboard = new Chessboard();
        //chessboard.updateSprites();
        panels[4].add(chessboard, constraints);

        // Add game information to center right panel
        constraints.fill = GridBagConstraints.BOTH;
        gameInformation = new GameInformation();
        panels[5].add(gameInformation, constraints);

        resizePanels();
        gameInformation.setFENText(logic.generateFEN());
        gameInformation.repaint();
        chessboard.updateSprites();
        frame.setVisible(true);
    }

    public void resizePanels() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.fill = GridBagConstraints.BOTH;

        for (int i = 0; i < 9; i++) {
            switch (i) {
                case 0, 2, 6, 8:
                    constraints.gridx = (i % 3 == 0) ? 0 : 2;
                    constraints.gridy = (i < 3) ? 0 : (i < 6) ? 1 : 2;
                    constraints.weightx = 0.3;
                    constraints.weighty = 0.1;
                    panels[i].setPreferredSize(new Dimension((int) (frame.getWidth() * 0.3), (int) (frame.getHeight() * 0.1)));
                    break;
                case 1, 7:
                    constraints.gridx = 1;
                    constraints.gridy = (i == 1) ? 0 : 2;
                    constraints.weightx = 0.4;
                    constraints.weighty = 0.1;
                    panels[i].setPreferredSize(new Dimension((int) (frame.getWidth() * 0.4), (int) (frame.getHeight() * 0.1)));
                    break;
                case 3, 5:
                    constraints.gridx = (i == 3) ? 0 : 2;
                    constraints.gridy = 1;
                    constraints.weightx = 0.3;
                    constraints.weighty = 0.8;
                    panels[i].setPreferredSize(new Dimension((int) (frame.getWidth() * 0.3), (int) (frame.getHeight() * 0.8)));
                    break;
                case 4:
                    constraints.gridx = 1;
                    constraints.gridy = 1;
                    constraints.weightx = 0.4;
                    constraints.weighty = 0.8;
                    panels[i].setPreferredSize(new Dimension((int) (frame.getWidth() * 0.4), (int) (frame.getHeight() * 0.8)));
                    break;
            }
            frame.add(panels[i], constraints);
        }
        frame.revalidate();
        frame.repaint();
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

        // Ensure chessboard is square
        @Override
        public Dimension getPreferredSize() {
            int size = (int) Math.min(panels[4].getWidth() * 0.9, panels[4].getHeight() * 0.9);
            return new Dimension(size, size);
        }

        public Chessboard() {
            int intPos;
            boolean color = true;
            GridBagConstraints constraints = new GridBagConstraints();
            setLayout(new GridLayout(8, 8));

            for (int row = 0; row < 8; row++) { // Fix: Use 8 instead of 7
                for (int col = 0; col < 8; col++) { // Fix: Use 8 instead of 7
                    intPos = (7 - row) * 8 + (col); // Fix: Use 8 instead of 7 for correct indexing
                    tiles[(7 - row) * 8 + (col)] = new ChessTile(intPos);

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
                if (!GameLogic.getBitAtIndex(logic.getWPieces() | logic.getBPieces(), i)) {
                    tiles[i].setImage(null);
                } else {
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

                    boolean isWhiteTurn = logic.moveNum % 2 == 0;
                    boolean isWhitePiece = logic.getColor(index);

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
                    // Attempt move if trying to move to empty square
                    if (((logic.getBitboardIndex(index) == -1)
                            || logic.handler.takeMove(new int[]{index/8,index%8}, isWhiteTurn))
                            && chessboard.selectedTile != -1) {
                        int[][] move = new int[][]{{chessboard.selectedTile / 8, chessboard.selectedTile % 8},
                                {index / 8, index % 8}};
                        if (logic.inputMove(move)) { // Move succeeded
                            chessboard.tiles[chessboard.selectedTile].isSelected = false;
                            gameInformation.setPlayerMoveText(isWhiteTurn ? "Black to move" : "White to move");
                            gameInformation.setAdvantageText(logic.handler.calculateScore());
                            gameInformation.setFENText(logic.generateFEN());
                            gameInformation.repaint();}
                        else { System.out.println(logic.moveNum + " " + index + " " + chessboard.selectedTile); }
                    }
                    chessboard.updateSprites();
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
            if ((logic.getBitboardIndex(index) == 5 && logic.whiteCheck) || (logic.getBitboardIndex(index) == 11 && logic.blackCheck)) {
                tileColor = new Color(255, 0, 0, 80); // King check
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
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.fill = GridBagConstraints.BOTH;

            playerMoveLabel = new JLabel("White to move", SwingConstants.CENTER);
            playerMoveLabel.setFont(new Font("Futura", Font.BOLD, 12));
            playerMoveLabel.setOpaque(true);
            playerMoveLabel.setBackground(Color.WHITE);

            // Create a panel to hold the label and set its layout to BorderLayout
            labelPanel = new JPanel(new BorderLayout());
            labelPanel.add(playerMoveLabel, BorderLayout.CENTER);

            // Set constraints for the label panel to take up the top 1/3 of the panel
            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.weightx = 1.0;
            constraints.weighty = 0.25;
            add(labelPanel, constraints);

            // Advantage Text
            advantageLabel = new JLabel("+0, Tied", SwingConstants.CENTER);
            advantageLabel.setFont(new Font("Futura", Font.BOLD, 12));
            advantageLabel.setOpaque(true);
            advantageLabel.setBackground(Color.WHITE);

            advantagePanel = new JPanel(new BorderLayout());
            constraints.gridy = 1;
            constraints.weighty = 0.25;
            advantagePanel.add(advantageLabel, BorderLayout.CENTER);
            add(advantagePanel, constraints);

            // Add a filler panel to take up the remaining 2/3 of the panel
            FENPanel = new JPanel(new GridBagLayout());
            FENLabel = new JTextField(SwingConstants.CENTER);
            FENCopy = new ClipboardCopy(FENLabel);
            FENLabel.setText("FEN");
            FENLabel.setEditable(false);
            FENLabel.setFocusable(false);
            FENLabel.setFont(new Font("Futura", Font.BOLD, 7));
            FENLabel.setOpaque(true);
            FENLabel.setBackground(Color.WHITE);
            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.weightx = 1.0;
            constraints.weighty = 0.5;
            constraints.gridwidth = 2;
            FENPanel.add(FENLabel, constraints);
            constraints.gridy = 1;
            constraints.weightx = 0.1;
            constraints.gridwidth = 1;
            FENPanel.add(FENCopy, constraints);
            constraints.gridx = 1;
            constraints.weightx = 0.9;
            FENEntry = new ClipboardPaste(FENLabel, logic);
            FENPanel.add(FENEntry, constraints);
            constraints.gridx = 0;
            constraints.gridy = 2;
            constraints.weightx = 1.0;
            constraints.weighty = 0.25;
            add(FENPanel, constraints);

            checkmatePanel = new JPanel(new BorderLayout());
            checkmateLabel = new JLabel("Checkmate!", SwingConstants.CENTER);
            checkmateLabel.setFont(new Font("Futura", Font.BOLD, 12));
            checkmateLabel.setOpaque(true);
            checkmateLabel.setBackground(Color.WHITE);
            checkmatePanel.setVisible(true); // Initially hidden
            constraints.gridy = 3;
            constraints.weighty = 0.25;
            checkmatePanel.add(checkmateLabel, BorderLayout.CENTER);
            add(checkmatePanel, constraints);

            // Set fixed sizes for the child panels
            setFixedSize(labelPanel, this.getWidth(), (int) (this.getHeight() * 0.25));
            setFixedSize(advantagePanel, this.getWidth(), (int) (this.getHeight() * 0.25));
            setFixedSize(FENPanel, this.getWidth(), (int) (this.getHeight() * 0.25));
            setFixedSize(checkmatePanel, this.getWidth(), (int) (this.getHeight() * 0.25));

            // Add a component listener to resize the font dynamically
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    resizeText();
                }
            });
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
            if (score == 0) { text = "+" + text + ", Tied"; advantageLabel.setText(text); }
            else if (score < 0) { text = text + ", Black advantage"; advantageLabel.setText(text); }
            else { text = "+" + text + ", White advantage"; advantageLabel.setText(text); }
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

        private void setFixedSize(JComponent component, int width, int height) {
            Dimension size = new Dimension(width, height);
            component.setPreferredSize(size);
            component.setMinimumSize(size);
            component.setMaximumSize(size);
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
                    logic.loadFEN(text);
                }
            });
        }
    }
}