import java.util.*;
import java.util.stream.Collectors;

public class GameLogic {
    // Create 64 bit bitboards to use
    private long WP, WN, WB, WR, WQ, WK; // White pieces, bitboards 0, 1, 2, 3, 4, 5 respectively
    private long BP, BN, BB, BR, BQ, BK; // Black pieces, bitboards 6, 7, 8, 9, 10, 11 respectively
    private long WPieces, BPieces;
    private long[] bitboards = new long[12];
    private int move = -1;
    public int moveNum = 0;
    private boolean whiteCheck = false;
    private boolean blackCheck = false;
    private MoveHandler handler = null;

    public GameLogic() {
        this.handler = new MoveHandler(this);
        resetBoard();

        updatePieces(true);
        updatePieces(false); // Update composite WPieces and BPieces
        System.out.println(displayBoardColors()); // Initial chessboard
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

        input = input.replaceAll(" ", ""); // Remove expected space in position 2
        String startPosition = String.valueOf(input.charAt(0)) + input.charAt(1);
        String endPosition = String.valueOf(input.charAt(2)) + input.charAt(3);
        boolean isWhite = moveNum % 2 == 0;

        // Ensure input char are either numeric or alphabetic
        for (int i = 0; i < input.length(); i++) {
            if (!Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9).contains(Character.getNumericValue(input.charAt(i))) && !Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h").contains(String.valueOf(input.charAt(i)))) {
                System.out.println("[ILLEGAL INPUT] Incorrect format");
                return false;
            }
        }

        int intStart = getChessInt(startPosition, fileToIndex, rankToIndex);
        int intEnd = getChessInt(endPosition, fileToIndex, rankToIndex);
        int[] arrStart = handler.intToArray(intStart);
        int[] arrEnd = handler.intToArray(intEnd);
        int pieceBitboard = getBitboardIndex(intStart);

        if (getColor(intStart) != isWhite) {
            System.out.println("[ILLEGAL INPUT] Can't move opponent's piece");
            return false;
        }

        if (handler.isLegalMove(arrStart, arrEnd, pieceBitboard)) {
            movePiece(new int[][]{{intStart / 8, intStart % 8}, {intEnd / 8, intEnd % 8}}); // Move to unoccupied square

            // TODO: Fix whatever is wrong wit this
            StringBuilder message = new StringBuilder();
            message.append("[MOVE] Successfully moved " + getChessString(intStart) + " to " + getChessString(intEnd));
            if (handler.takeMove(arrEnd, isWhite)) {
                int takeIndex = isWhite ? getBitboardIndex(getBlackPieceIndex(arrEnd[0]*8+arrEnd[1])) : getBitboardIndex(getWhitePieceIndex(arrEnd[0]*8+arrEnd[1]));
                bitboards[takeIndex] = setBit(getBitboard(takeIndex), arrEnd[0]*8+arrEnd[1], false);
                updatePieces(!isWhite);
                message.append(", take move");
            }
            System.out.println(message);

            StringBuilder threatenedMessage = new StringBuilder();
            threatenedMessage.append("[DEBUG] Threatened squares: ");
            for (int i : GameLogic.getSetBitIndices(handler.threatenedSquares(isWhite))) {
                threatenedMessage.append(GameLogic.getChessString(i)).append(", ");
            }
            System.out.println(threatenedMessage);

            System.out.println("Opponent in check: " + handler.inCheck(!isWhite));
            return true;
        }

        System.out.println("[ILLEGAL INPUT] Illegal move");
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

        updatePieces(true);
        updatePieces(false); // Update composite WPieces and BPieces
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

    public void movePiece(int[][] move) {
        int index = getBitboardIndexArr(move[0]);
        int startPosition = move[0][0] * 8 + move[0][1];
        int endPosition = move[1][0] * 8 + move[1][1];

        bitboards[index] = setBit(bitboards[index], startPosition, false);
        bitboards[index] = setBit(bitboards[index], endPosition, true);
        updatePieces(true);
        updatePieces(false);
        moveNum++;

        StringBuilder message = new StringBuilder();
    }

    // TODO : This shit is fucked

    public boolean isInCheck(long[] currentBitboards, boolean isWhite) {
        return false;
    }
        /*long[] opponentPieces;
        long kingBitboard;
        if (isWhite) {
            opponentPieces = Arrays.copyOfRange(currentBitboards, 6, 11);
            kingBitboard = currentBitboards[5];
        } else {
            opponentPieces = Arrays.copyOfRange(currentBitboards, 0, 5);
            kingBitboard = currentBitboards[11];
        }
        for (long currentBitboard : opponentPieces) {
            ArrayList<Integer> positions = getSetBitIndices(currentBitboard);
            for (int piece : positions) {
                ArrayList<Long> moves = generatePieceMoves(piece);
                for (long legalMove : moves) {
                    if (legalMove == kingBitboard) {
                        System.out.println("In check");
                        if (isWhite) {
                            whiteCheck = true;
                        } else {
                            blackCheck = true;
                        }
                        return true;
                    }
                }
            }
        }
        if (isWhite) {
            whiteCheck = false;
        } else {
            blackCheck = false;
        }
        return false;
    }*/

    /*public boolean isCheckmate(long kingBitboard, long[] opponentBitboards, long[] ownBitboards) {
        if (!isInCheck(kingBitboard, opponentBitboards)) {
            return false;
        }

        // Generate all possible moves for the king and other pieces
        long[] possibleMoves = generatePossibleMoves(kingBitboard, ownBitboards);

        // Check if any move can prevent the check
        for (long move : possibleMoves) {
            if (!isInCheck(move, opponentBitboards)) {
                return false;
            }
        }

        return true;
    }*/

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

    public long getBitboard(int board) {
        return bitboards[board];
    }

    public long getWPieces() {
        return WPieces;
    }

    public long getBPieces() {
        return BPieces;
    }

    public String toBinaryString(long value) {
        return String.format("%64s", Long.toBinaryString(value)).replace(' ', '0');
    }
}