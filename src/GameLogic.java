import java.util.*;
import java.util.stream.Collectors;

public class GameLogic {
    // Create 64 bit bitboards to use
    private long WP, WN, WB, WR, WQ, WK; // White pieces, bitboards 0, 1, 2, 3, 4, 5 respectively
    private long BP, BN, BB, BR, BQ, BK; // Black pieces, bitboards 6, 7, 8, 9, 10, 11 respectively
    private long WPieces, BPieces;
    private long[] bitboards = new long[12];
    public int moveNum;
    boolean whiteCheck;
    boolean blackCheck;
    boolean[] whiteCastle = new boolean[2];
    boolean[] blackCastle = new boolean[2];
    Object whitePlayer;
    Object blackPlayer;
    public MoveHandler handler = null;

    public GameLogic() {
        this.handler = new MoveHandler(this);
        loadFEN("6k1/5p2/6p1/8/7p/8/6PP/6K1 b - - 0 0");

        updatePieces(true);
        updatePieces(false); // Update composite WPieces and BPieces
        System.out.println(displayBoardColors()); // Initial chessboard

        checkBotMove();
    }

    public boolean parseInput(String input) { // Used for text-based game
        if (input.length() != 5) {
            System.out.println("[ILLEGAL INPUT] Incorrect length (format: \"a1 a1\")");
            return false;
        }

        // Dictionary for the file (column)
        HashMap<Character, Integer> fileToIndex = new HashMap<>();
        fileToIndex.put('a', 0);
        fileToIndex.put('b', 1);
        fileToIndex.put('c', 2);
        fileToIndex.put('d', 3);
        fileToIndex.put('e', 4);
        fileToIndex.put('f', 5);
        fileToIndex.put('g', 6);
        fileToIndex.put('h', 7);
        // Dictionary for the rank (row)
        HashMap<Character, Integer> rankToIndex = new HashMap<>();
        rankToIndex.put('1', 0);
        rankToIndex.put('2', 8);
        rankToIndex.put('3', 16);
        rankToIndex.put('4', 24);
        rankToIndex.put('5', 32);
        rankToIndex.put('6', 40);
        rankToIndex.put('7', 48);
        rankToIndex.put('8', 56);

        // Ensure input char are either numeric or alphabetic
        input = input.replaceAll(" ", ""); // Remove expected space in position 2
        for (int i = 0; i < input.length(); i++) {
            if (!Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9).contains(Character.getNumericValue(input.charAt(i))) && !Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h").contains(String.valueOf(input.charAt(i)))) {
                System.out.println("[ILLEGAL INPUT] Incorrect format");
                return false;
            }
        }
        String startPosition = String.valueOf(input.charAt(0)) + input.charAt(1);
        String endPosition = String.valueOf(input.charAt(2)) + input.charAt(3);

        boolean isWhite = moveNum % 2 == 0;
        int intStart = getChessInt(startPosition, fileToIndex, rankToIndex);
        int intEnd = getChessInt(endPosition, fileToIndex, rankToIndex);

        if (getColor(intStart) != isWhite) {
            System.out.println("[ILLEGAL INPUT] Can't move opponent's piece");
            return false;
        }
        if (!handler.attemptMove(intStart, intEnd, getBitboardIndex(intStart), isWhite)) {
            System.out.println("[ILLEGAL INPUT] Illegal move");
            return false;
        }
        return false;
    }

    public boolean inputMove(int[][] move) {
        for (int[] outer : move) {
            for (int inner : outer) {
                if (!(inner >= 0) || !(inner < 8)) {
                    System.out.println("[DEBUG] Move out of bounds");
                }
            }
        }
        int intStart = move[0][0] * 8 + move[0][1];
        int intEnd = move[1][0] * 8 + move[1][1];
        int pieceBitboard = getBitboardIndex(intStart);
        if (getColor(intStart) != (moveNum % 2 == 0)) {
            System.out.println("[MOVE] Cannot move out of turn"); return false; }

        // If next player is not user input and current move is white's, calculate move
        if (handler.attemptMove(intStart, intEnd, pieceBitboard, moveNum % 2 == 0)) {
            checkBotMove();
            return true;
        }
        return false;
    }

    public void resetBoard() {
        for (int i = 0; i < 12; i++) {
            bitboards[i] = setBitRange(bitboards[i], 0, 63, false);
        }

        // Set white and black bitboards to all starting position
        WP = setBitRange(WP, 8, 15, true); // White pawns
        WR = setBit(WR, 0, true) | setBit(WR, 7, true); // White rooks
        WN = setBit(WN, 1, true) | setBit(WN, 6, true); // White knights
        WB = setBit(WB, 2, true) | setBit(WB, 5, true); // White bishops
        WQ = setBit(WQ, 3, true); // White queen
        WK = setBit(WK, 4, true); // White king

        BP = setBitRange(BP, 48, 55, true); // Black pawns
        BR = setBit(BR, 56, true) | setBit(BR, 63, true); // Black rooks
        BN = setBit(BN, 57, true) | setBit(BN, 62, true); // Black knights
        BB = setBit(BB, 58, true) | setBit(BB, 61, true); // Black bishops
        BQ = setBit(BQ, 59, true); // Black queen
        BK = setBit(BK, 60, true); // Black king

        // Create references to individual bitboards
        bitboards[0] = WP;
        bitboards[1] = WN;
        bitboards[2] = WB;
        bitboards[3] = WR;
        bitboards[4] = WQ;
        bitboards[5] = WK;
        bitboards[6] = BP;
        bitboards[7] = BN;
        bitboards[8] = BB;
        bitboards[9] = BR;
        bitboards[10] = BQ;
        bitboards[11] = BK;

        whiteCastle[0] = true; whiteCastle[1] = true;
        blackCastle[0] = true; blackCastle[1] = true;

        updatePieces(true);
        updatePieces(false); // Update composite WPieces and BPieces
    }

    public void loadFEN(String fen) {
        // Reset all bitboards
        for (int i = 0; i < 12; i++) {
            bitboards[i] = 0L;
        }

        WP = WN = WB = WR = WQ = WK = 0L;
        BP = BN = BB = BR = BQ = BK = 0L;
        WPieces = BPieces = 0L;
        whiteCheck = false;
        blackCheck = false;

        // Split FEN
        String[] parts = fen.split(" ");
        String board = parts[0];
        String turn = parts[1];
        String castling = parts.length > 2 ? parts[2] : "-";
        String enPassant = parts.length > 3 ? parts[3] : "-";
        String halfmoveStr = parts.length > 4 ? parts[4] : "0";
        String fullmoveStr = parts.length > 5 ? parts[5] : "1";

        int rank = 7;
        int file = 0;

        for (char c : board.toCharArray()) {
            if (c == '/') {
                rank--;
                file = 0;
            } else if (Character.isDigit(c)) {
                file += c - '0';
            } else {
                int square = rank * 8 + file;

                switch (c) {
                    case 'P': WP = setBit(WP, square, true); break;
                    case 'N': WN = setBit(WN, square, true); break;
                    case 'B': WB = setBit(WB, square, true); break;
                    case 'R': WR = setBit(WR, square, true); break;
                    case 'Q': WQ = setBit(WQ, square, true); break;
                    case 'K': WK = setBit(WK, square, true); break;
                    case 'p': BP = setBit(BP, square, true); break;
                    case 'n': BN = setBit(BN, square, true); break;
                    case 'b': BB = setBit(BB, square, true); break;
                    case 'r': BR = setBit(BR, square, true); break;
                    case 'q': BQ = setBit(BQ, square, true); break;
                    case 'k': BK = setBit(BK, square, true); break;
                }
                file++;
            }
        }

        // Assign bitboards
        bitboards[0] = WP;
        bitboards[1] = WN;
        bitboards[2] = WB;
        bitboards[3] = WR;
        bitboards[4] = WQ;
        bitboards[5] = WK;
        bitboards[6] = BP;
        bitboards[7] = BN;
        bitboards[8] = BB;
        bitboards[9] = BR;
        bitboards[10] = BQ;
        bitboards[11] = BK;

        updatePieces(true);
        updatePieces(false);

        // Set move number and turn
        moveNum = (Integer.parseInt(fullmoveStr) - 1) * 2;
        if ("b".equals(turn)) {
            moveNum += 1;
        }

        // Optional: parse halfmove clock separately if needed
        // int halfmoveClock = Integer.parseInt(halfmoveStr);

        // Set whiteCheck and blackCheck based on current king safety
        whiteCheck = handler.inCheck(true);
        blackCheck = handler.inCheck(false);
    }

    public String generateFEN() {
        char[] board = new char[64];
        Arrays.fill(board, ' ');

        char[] pieceSymbols = {
                'P', 'N', 'B', 'R', 'Q', 'K', // White pieces
                'p', 'n', 'b', 'r', 'q', 'k'  // Black pieces
        };

        // Fill board array with piece letters using bitboards
        for (int i = 0; i < 12; i++) {
            long bitboard = bitboards[i];
            for (int square = 0; square < 64; square++) {
                if ((bitboard & (1L << square)) != 0) {
                    board[square] = pieceSymbols[i];
                }
            }
        }

        // Construct FEN board layout string
        StringBuilder fen = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                char piece = board[rank * 8 + file];
                if (piece == ' ') {
                    empty++;
                } else {
                    if (empty > 0) {
                        fen.append(empty);
                        empty = 0;
                    }
                    fen.append(piece);
                }
            }
            if (empty > 0) {
                fen.append(empty);
            }
            if (rank > 0) fen.append('/');
        }

        // Active color
        String activeColor = (moveNum % 2 == 0) ? "w" : "b";

        // Placeholder castling rights and en passant (can be customized later)
        StringBuilder castling = new StringBuilder();
        boolean[] castleArray = new boolean[4];
        System.arraycopy(whiteCastle, 0, castleArray, 0, 2);
        System.arraycopy(blackCastle, 0, castleArray, 2, 2);
        for (int i = 0; i < 4; i++) {
            if (castleArray[i]) {
                switch (i) {
                    case 0: castling.append("K"); break;
                    case 1: castling.append("Q"); break;
                    case 2: castling.append("k"); break;
                    case 3: castling.append("q"); break;
                    default: break;
                }
            }
        }
        if (castling.isEmpty()) { castling.append("-"); }
        String enPassant = "-";

        // Halfmove clock and fullmove number (simple placeholders for now)
        int halfmoveClock = 0;
        int fullmoveNumber = moveNum / 2 + 1;

        fen.append(" ").append(activeColor)
                .append(" ").append(castling)
                .append(" ").append(enPassant)
                .append(" ").append(halfmoveClock)
                .append(" ").append(fullmoveNumber);

        return fen.toString();
    }

    boolean checkBotMove() {
        boolean isWhiteTurn = moveNum % 2 == 0;

        // Method is called during current move, so need to check if opposite player is bot
        if (!isWhiteTurn && blackPlayer instanceof Bot_v2) {
            while (true) {
                int[][] computerMove = ((Bot_v2) blackPlayer).calculateMove(this);
                int from = computerMove[0][0] * 8 + computerMove[0][1];
                int to = computerMove[1][0] * 8 + computerMove[1][1];
                if (handler.attemptMove(from, to, getBitboardIndex(from), false)) { // false for black
                    break;
                }
            }
            return true;
        } else if (isWhiteTurn && whitePlayer instanceof Bot_v2) {
            while (true) {
                int[][] computerMove = ((Bot_v2) whitePlayer).calculateMove(this);
                int from = computerMove[0][0] * 8 + computerMove[0][1];
                int to = computerMove[1][0] * 8 + computerMove[1][1];
                if (handler.attemptMove(from, to, getBitboardIndex(from), true)) { // true for white
                    break;
                }
            }
            return true;
        }
        return false;
    }


    public String displayBoardColors() {
        StringBuilder output = new StringBuilder();
        String piece = "";
        output.append("\nCurrent board:");

        for (int row = 7; row >= 0; row--) {
            output.append("\n").append(row + 1 + " ");
            for (int col = 0; col < 8; col++) {
                switch (getBitboardIndex(row * 8 + col)) {
                    case 0:
                        piece = "WP";
                        break;
                    case 1:
                        piece = "WN";
                        break;
                    case 2:
                        piece = "WB";
                        break;
                    case 3:
                        piece = "WR";
                        break;
                    case 4:
                        piece = "WQ";
                        break;
                    case 5:
                        piece = "WK";
                        break;
                    case 6:
                        piece = "BP";
                        break;
                    case 7:
                        piece = "BN";
                        break;
                    case 8:
                        piece = "BB";
                        break;
                    case 9:
                        piece = "BR";
                        break;
                    case 10:
                        piece = "BQ";
                        break;
                    case 11:
                        piece = "BK";
                        break;
                    default:
                        piece = "  ";
                        break;
                }
                output.append(piece).append(" ");
            }
        }
        output.append("\n  a  b  c  d  e  f  g  h");
        int score = handler.calculateScore(); // Add score
        if (score >= 0) {
            output.append("\nAdvantage: +").append(String.valueOf(score));
        } else {
            output.append("\nAdvantage: ").append(String.valueOf(score));
        }
        if (moveNum % 2 == 0) {
            output.append("\nWhite to move\n");
        } else {
            output.append("\nBlack to move\n");
        }
        return output.toString();
    }

    public static boolean getBitAtIndex(long bitboard, int index) {
        if (index < 0 || index >= 64) {
            throw new IllegalArgumentException("Index out of range for a long (0-63)");
        }

        long mask = 1L << index;
        return (bitboard & mask) != 0;
    }

    public static long setBit(long bitboard, int position, boolean setTrue) {
        if (position < 0 || position > 63) {
            throw new IllegalArgumentException("Position must be between 0 and 63");
        }
        if (setTrue) {
            bitboard |= (1L << position);
        } else {
            bitboard &= ~(1L << position); // Clear the bit
        } // Use bitwise OR to set the bit}
        return bitboard;
    }

    public long setBitRange(long bitboard, int start, int end, boolean setTrue) {
        // Given a bitboard, loop over every position in range and change it to 1 or 0 based on setTrue
        for (int i = start; i <= end; i++) {
            if (setTrue) {
                bitboard |= (1L << i);
            } else {
                bitboard &= ~(1L << i);
            }
        }
        return bitboard;
    }

    public int getBitboardIndexArr(int[] arrPosition) {
        int position = arrPosition[0] * 8 + arrPosition[1];

        return getBitboardIndex(position);
    }

    public int getBitboardIndex(int position) {
        if (position < 0 || position > 63) {
            return -1;
        }
        if (getBitAtIndex(WPieces, position)) {
            return getWhitePieceIndex(position);
        } else if (getBitAtIndex(BPieces, position)) {
            return getBlackPieceIndex(position);
        }
        return -1;
    }

    private int getWhitePieceIndex(int position) {
        for (int i = 0; i < 6; i++) { // First 6 indices are for white pieces
            if (getBitAtIndex(bitboards[i], position)) {
                return i;
            }
        }
        return -1;
    }

    private int getBlackPieceIndex(int position) {
        for (int i = 6; i < 12; i++) { // Next 6 indices are for black pieces
            if (getBitAtIndex(bitboards[i], position)) {
                return i;
            }
        }
        return -1;
    }

    public boolean getColor(int position) {
        return ((0 <= getBitboardIndex(position)) && (getBitboardIndex(position) < 6)); // White if true
    }

    public void updatePieces(boolean isWhite) {
        if (isWhite) {
            WP = bitboards[0];
            WN = bitboards[1];
            WB = bitboards[2];
            WR = bitboards[3];
            WQ = bitboards[4];
            WK = bitboards[5];
            WPieces = WP | WN | WB | WR | WQ | WK;
        } else {
            BP = bitboards[6];
            BN = bitboards[7];
            BB = bitboards[8];
            BR = bitboards[9];
            BQ = bitboards[10];
            BK = bitboards[11];
            BPieces = BP | BN | BB | BR | BQ | BK;
        }
    }

    public static ArrayList<Integer> getSetBitIndices(long bitboard) {
        ArrayList<Integer> indices = new ArrayList<>();
        for (int j = 0; j < 64; j++) {
            if ((bitboard & (1L << j)) != 0) {
                indices.add(j);
            }
        }
        return indices;
    }

    private int matchBitboard(long bitboard) {
        for (int i = 0; i < 12; i++) {
            if (bitboards[i] == bitboard) {
                return i;
            }
        }
        return -1;
    }

    public static int getChessInt(String position, HashMap<Character, Integer> fileToIndex, HashMap<Character, Integer> rankToIndex) {
        if (position.length() != 2) {
            return -1;
        }

        char file = position.charAt(0);
        char rank = position.charAt(1);

        if (fileToIndex.containsKey(file) && rankToIndex.containsKey(rank)) {
            return fileToIndex.get(file) + rankToIndex.get(rank);
        } else {
            return -1;
        }
    }

    public static String getChessString(int position) { // Convert integer position to algebraic notation
        // Dictionary for the file (column)
        HashMap<Integer, Character> indexToFile = new HashMap<>();
        indexToFile.put(0, 'a');
        indexToFile.put(1, 'b');
        indexToFile.put(2, 'c');
        indexToFile.put(3, 'd');
        indexToFile.put(4, 'e');
        indexToFile.put(5, 'f');
        indexToFile.put(6, 'g');
        indexToFile.put(7, 'h');

        int file = position % 8;
        int rank = (position / 8);

        return String.valueOf(indexToFile.get(file)) +
                (rank + 1);
    }

    public void setBitboard(int bitboardIndex, int intPos, boolean setTrue, boolean isWhite) {
        bitboards[bitboardIndex] = setBit(getBitboard(bitboardIndex), intPos, setTrue);
        updatePieces(isWhite); updatePieces(!isWhite);
    }

    public long getBitboard(int board) {
        return bitboards[board];
    }

    public long getWPieces() {
        return WPieces;
    }

    public long getBPieces() {
        return BPieces;
    }

    public long[] getBitboards() {
        return bitboards;
    }

    public void setPlayers(Object whitePlayer, Object blackPlayer) {
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
    }

    public static String toBinaryString(long value) {
        return String.format("%64s", Long.toBinaryString(value)).replace(' ', '0');
    }
}