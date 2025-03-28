import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.*;
import java.util.ArrayList;

public class ChessGUI {
    private final JFrame frame;
    private int width;
    private int height;
    public Chessboard chessboard;
    public GameInformation gameInformation;
    public JPanel[] panels;
    public GameLogic logic = Main.logic;
    public Label playerMoveLabel = new Label("White to move");

    // Constructor
    public ChessGUI(int inputWidth, int inputHeight) {
        frame = new JFrame();
        height = inputHeight;
        width = inputWidth;
    }

    public void setUpGUI() {
        frame.setLayout(new GridBagLayout());
        frame.setSize(width, height);
        frame.setTitle("Chess");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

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
        /*public ChessTile[] tiles = new ChessTile[64];

        // Ensure chessboard is square
        @Override
        public Dimension getPreferredSize() {
            int size = (int) Math.min(panels[4].getWidth() * 0.9, panels[4].getHeight() * 0.9);
            return new Dimension(size, size);
        }

        public Chessboard() {
            int i;
            boolean color = true;
            GridBagConstraints constraints = new GridBagConstraints();
            setLayout(new GridLayout(8, 8));

            for (i = 0; i < 64; i++) {
                tiles[i] = new ChessTile(i);

                constraints.gridx = i % 8;
                constraints.gridy = 7 - i / 8;

                color = !(color); // Every tile, alternate color
                if (i % 8 == 0) {
                    color = !color;
                } // Every row, alternate color
                if (color) {
                    tiles[i].setBackground(new Color(238, 238, 210)); // White
                } else {
                    tiles[i].setBackground(new Color(118, 150, 86)); // Black
                }

                add(tiles[i], constraints);
            }*/
        }

        public void updateSprites() {
            int i;

            /*for (i = 0; i < 64; i++) {
                if (!GameLogic.getBitAtIndex(logic.WPieces | logic.BPieces, i)) {
                    tiles[i].setImage("");
                }

                // Check for all white pieces
                if (GameLogic.getBitAtIndex(logic.getWPieces(), i)) {
                    tiles[i].setImage("assets/w_pawn_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.WN, i)) {
                    tiles[i].setImage("assets/w_knight_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.WR, i)) {
                    tiles[i].setImage("assets/w_rook_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.WQ, i)) {
                    tiles[i].setImage("assets/w_queen_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.WB, i)) {
                    tiles[i].setImage("assets/w_bishop_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.WK, i)) {
                    tiles[i].setImage("assets/w_king_png_shadow_128px.png");
                }

                // Check for all black pieces
                if (GameLogic.getBitAtIndex(logic.BP, i)) {
                    tiles[i].setImage("assets/b_pawn_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.BN, i)) {
                    tiles[i].setImage("assets/b_knight_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.BR, i)) {
                    tiles[i].setImage("assets/b_rook_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.BQ, i)) {
                    tiles[i].setImage("assets/b_queen_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.BB, i)) {
                    tiles[i].setImage("assets/b_bishop_png_shadow_128px.png");
                }
                if (GameLogic.getBitAtIndex(logic.BK, i)) {
                    tiles[i].setImage("assets/b_king_png_shadow_128px.png");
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
                    if (logic.getBitboardIndex(index) == -1 && logic.move == -1) { // If the square selected is empty and we haven't already selected a piece, return
                        return;
                    }

                    boolean isWhiteTurn = logic.moveNum % 2 == 0;
                    boolean isWhitePiece = logic.getColor(index);

                    if ((isWhiteTurn && isWhitePiece) || (!isWhiteTurn && !isWhitePiece) || logic.move != -1) { // Check if it's the correct color's turn
                        if (logic.move == -1) { // If piece not currently selected, select this tile
                            logic.setMove(index);
                            isSelected = true;
                        } else if (GameLogic.getBitAtIndex(logic.WPieces, logic.move) && (GameLogic.getBitAtIndex(logic.WPieces, index))
                                || (GameLogic.getBitAtIndex(logic.BPieces, logic.move)) && (GameLogic.getBitAtIndex(logic.BPieces, index))) {
                                // If selected and current piece are same color, move selection
                            chessboard.tiles[logic.move].isSelected = false;
                            isSelected = true;
                            logic.setMove(index);
                        } else if (logic.getBitboardIndex(logic.move) != -1) { // Must be nested
                            if ((isWhiteTurn && logic.whiteCheck) || (!isWhiteTurn && logic.blackCheck)) { // If current player is in check
                                System.out.println("Checking if still in check");

                                // Create a deep copy of the bitboards
                                long[] testBitboards = logic.bitboards.clone();

                                // Set the bits for the move
                                testBitboards[logic.getBitboardIndex(logic.move)] = logic.setBit(testBitboards[logic.getBitboardIndex(logic.move)], index, true);
                                testBitboards[logic.getBitboardIndex(logic.move)] = logic.setBit(testBitboards[logic.getBitboardIndex(logic.move)], logic.move, false);

                                System.out.println(logic.toBinaryString(testBitboards[11]));

                                // Check if still in check after the move
                                if (logic.isInCheck(testBitboards, isWhiteTurn)) {
                                    System.out.println("Still in check");
                                    return;
                                } else if (logic.isLegalMove(logic.move, index)) {
                                    // Make the move
                                    logic.movePiece(new int[][]{{}});

                                    // Update check status
                                    logic.isInCheck(logic.bitboards, true);
                                    logic.isInCheck(logic.bitboards, false);

                                    // Deselect the tile
                                    chessboard.tiles[logic.move].isSelected = false;

                                    // Reset the move
                                    logic.setMove(-1);

                                    // Update check flags
                                    if (logic.whiteCheck) {
                                        logic.whiteCheck = false;
                                    } else if (logic.blackCheck) {
                                        logic.blackCheck = false;
                                    }

                                    if (isWhiteTurn) {
                                        gameInformation.setPlayerMoveText("Black to move");
                                    } else {
                                        gameInformation.setPlayerMoveText("White to move");
                                    }
                                    gameInformation.setAdvantageText(GameLogic.calculateScore(logic.bitboards));

                                    chessboard.updateSprites();
                                    return;
                                }
                            }

                            if (logic.isLegalMove(logic.move, index)) { // Move piece and deselect
                                logic.movePiece(new int[][]{{logic.move/8, logic.move%8}, {index/8, index%8}});
                                logic.isInCheck(logic.bitboards, !isWhiteTurn);
                                chessboard.tiles[logic.move].isSelected = false;
                                logic.setMove(-1);
                                if (isWhiteTurn) {
                                    gameInformation.setPlayerMoveText("Black to move");
                                } else {
                                    gameInformation.setPlayerMoveText("White to move");
                                }
                                gameInformation.setAdvantageText(GameLogic.calculateScore(logic.bitboards));
                            }
                        }
                        chessboard.updateSprites();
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
            if (isSelected) {
                tileColor = new Color(180, 0, 180, 80); // Yellow with 80/255 transparency
            }
            /*if (!isSelected && isHovered && image == null && logic.move != -1) {
                g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            }
            // If hovered, draw a semi-transparent overlay
            if (isHovered && !isSelected) {
                tileColor = new Color(255, 255, 0, 80); // Yellow with 80/255 transparency
            }
            if ((logic.getBitboardIndex(index) == 5 && logic.whiteCheck) || (logic.getBitboardIndex(index) == 11 && logic.blackCheck)) {
                tileColor = new Color(255, 0, 0, 80);
            }
            g2.setColor(tileColor);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        public void setImage(String filepath) {
            this.image = Toolkit.getDefaultToolkit().getImage(filepath);
        }

        private void startAnimation() {
            animationTimer.stop();
        }*/
    }

    public class GameInformation extends JPanel {
        private JLabel playerMoveLabel;
        private JLabel advantageLabel;
        private JPanel labelPanel;
        private JPanel advantagePanel;
        private JPanel fillerPanel;

        public GameInformation() {
            setLayout(new GridBagLayout());
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.fill = GridBagConstraints.BOTH;

            playerMoveLabel = new JLabel("White to move", SwingConstants.CENTER);
            playerMoveLabel.setFont(new Font("Arial", Font.BOLD, 5));
            playerMoveLabel.setOpaque(true);
            playerMoveLabel.setBackground(Color.WHITE);

            // Create a panel to hold the label and set its layout to BorderLayout
            labelPanel = new JPanel(new BorderLayout());
            labelPanel.add(playerMoveLabel, BorderLayout.CENTER);

            // Set constraints for the label panel to take up the top 1/3 of the panel
            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.weightx = 1.0;
            constraints.weighty = 0.33;
            add(labelPanel, constraints);

            advantageLabel = new JLabel("+0, Tied", SwingConstants.CENTER);
            advantageLabel.setFont(new Font("Arial", Font.BOLD, 5));
            advantageLabel.setOpaque(true);
            advantageLabel.setBackground(Color.WHITE);

            // Add advantage panel
            advantagePanel = new JPanel(new BorderLayout());
            constraints.gridy = 1;
            constraints.weighty = 0.33;
            advantagePanel.add(advantageLabel, BorderLayout.NORTH);
            add(advantagePanel, constraints);

            // Add a filler panel to take up the remaining 2/3 of the panel
            fillerPanel = new JPanel();
            constraints.gridy = 2;
            constraints.weighty = 0.33;
            add(fillerPanel, constraints);

            // Set fixed sizes for the child panels
            setFixedSize(labelPanel, this.getWidth(), (int) (this.getHeight() * 0.33)); // Adjust the size as needed
            setFixedSize(advantagePanel, this.getWidth(), (int) (this.getHeight() * 0.33)); // Adjust the size as needed
            setFixedSize(fillerPanel, this.getWidth(), (int) (this.getHeight() * 0.33)); // Adjust the size as needed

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
        }

        public void setPlayerMoveText(String text) {
            playerMoveLabel.setText(text);
        }

        public void setAdvantageText(int score) {
            String text = String.valueOf(score);
            if (score == 0) { text = "+" + text + ", Tied"; advantageLabel.setText(text); }
            else if (score < 0) { text = text + ", Black advantage"; advantageLabel.setText(text); }
            else { text = "+" + text + ", White advantage"; advantageLabel.setText(text); }
        }

        private void setFixedSize(JComponent component, int width, int height) {
            Dimension size = new Dimension(width, height);
            component.setPreferredSize(size);
            component.setMinimumSize(size);
            component.setMaximumSize(size);
        }
    }
}