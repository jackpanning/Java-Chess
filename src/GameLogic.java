import java.util.*;
import java.util.stream.Collectors;

public class GameLogic {
    // Create 64 bit bitboards to use
    // White pieces are 0-5, black pieces are 6-11, composite white is 12, composite black is 13, composite pieces is 14
    // Order of bitboards is Pawn, Knight, Bishop, Rook, Queen, King
    private long[] bitboards = new long[15];
    public boolean whiteToMove;
    // TODO: Implement MoveManager LinkedList class
    private List<Move> moveHistory = new ArrayList<>();
    public int fullMoves;
    private int halfMoves;
    boolean whiteCheck;
    boolean blackCheck;
    int castlingRights;
    Object whitePlayer;
    Object blackPlayer;
    Map<Integer, Long> kMoves = new HashMap<>(); // Must be List<Integer> for hashmap keying

    private static final long NOT_A_FILE = 0xFEFEFEFEFEFEFEFEL;
    private static final long NOT_H_FILE = 0x7F7F7F7F7F7F7F7FL;
    private static final long NOT_RANK_1 = 0xFFFFFFFFFFFFFF00L;
    private static final long NOT_RANK_8 = 0x00FFFFFFFFFFFFFFL;

    public GameLogic() {
        loadFEN("r6r/1b2k1bq/8/8/7B/8/8/R3K2R b KQ - 3 2");
    }

    public boolean inputMove(int move) {
        int from = move & 63; // 63 = first 6 bits set
        int to = (move & 4032) >>> 6; // 4032 = first 6 bits unset, next 6 set
        checkBounds(from); checkBounds(to);

        if ((bitboards[14] & (1L << from)) == 0) {
            System.out.println("[MOVE HANDLER] Invalid move, \"to\" square unoccupied");
            System.out.println("[MOVE HANDLER] Invalid move, \"to\" square unoccupied");
            return false; } // Check if there is piece at "from" position
        if (((1L << from) & (whiteToMove ? bitboards[12] : bitboards[13])) == 0) {
            System.out.println("[MOVE HANDLER] Invalid move, cannot move opponent's piece");
            return false; }
        long pieceMoves = generatePieceMoves(from, getBitboardIndex(from));
        if ((pieceMoves & (1L << to)) == 0) { return false; } // Check if move is pseudo legal
        movePiece(from, to);

        // If a pseudo legal move puts the player into check, it is not actually legal and must be undone
        boolean currentlyChecked = (whiteToMove ? whiteCheck : blackCheck);
        if (inCheck(whiteToMove)) {
            undoLatestMove();
            if ((whiteToMove & !currentlyChecked) | (!whiteToMove & !currentlyChecked)) setCheck(whiteToMove, false);
            System.out.println("[CHECK DETECTION] Illegal move, " + (whiteToMove ? "White" : "Black") + " still in check");
            return false;
        }
        if (inCheck(!whiteToMove)) {
            System.out.println("[CHECK DETECTION] Opponent (" + (!whiteToMove ? "White" : "Black") + ") now in check");
            List<Integer> savingMoves = inCheckmate(!whiteToMove); // If opponent in check, determine if checkmate
            if (savingMoves.isEmpty()) {
                System.out.println("[CHECK DETECTION] " + (!whiteToMove ? "Black" : "White") + " is now checkmated");
            } else {
                StringBuilder message = new StringBuilder();
                int savingFrom = savingMoves.get(0) & 63; // 63 = first 6 bits set
                int savingTo = (savingMoves.get(0) & 4032) >>> 6; // 4032 = first 6 bits unset, next 6 set
                message.append("[CHECK DETECTION] Not in checkmate, saving moves: "
                        + getPositionString(savingFrom) + "/" + getPositionString(savingTo) + ", ");
                for (int i = 1;  i < savingMoves.size(); i++) {
                    savingFrom = savingMoves.get(i) & 63; // 63 = first 6 bits set
                    savingTo = (savingMoves.get(i) & 4032) >>> 6; // 4032 = first 6 bits unset, next 6 set
                    message.append(getPositionString(savingFrom) + "/" + getPositionString(savingTo) + ", ");
                }
                System.out.println(message);
            }
        }

        if (!whiteToMove) { fullMoves++; } // Only increment after black moves
        whiteToMove = !whiteToMove;
        System.out.println("[MOVE HANDLER] Successfully moved " + getMoveString(from, to) + " (" + from + "/" + to + ")");

        StringBuilder moveString = new StringBuilder();
        Move lastMove = moveHistory.get(moveHistory.size() - 1);
        moveString.append("[MOVE HISTORY] Most recent move:\n");
        moveString.append("From: " + lastMove._from + "\n");
        moveString.append("To: " + lastMove._to + "\n");
        moveString.append("Piece: " + lastMove._piece + "\n");
        moveString.append("Captured: " + lastMove._captured + "\n");
        moveString.append("Promotion: " + lastMove._promotion + "\n");
        moveString.append("En Passant: " + lastMove._isEnPassant + "\n");
        moveString.append("Castling: " + lastMove._isCastling + "\n");
        moveString.append("Double Push: " + lastMove._isDoublePush);
        System.out.println(moveString);
        System.out.println("White check: " + whiteCheck + "\nBlack check: " + blackCheck + "\n");

        return true;
    }

    public void movePiece(int from, int to) {
        int fromBitboard = getBitboardIndex(from);
        int toBitboard = getBitboardIndex(to); // Max value means no capture
        int promotion = 0; // Conceivably no reason to promote to knight so 0 = no promotion
        if ((fromBitboard == 0 && (to / 8 == 7)) || (fromBitboard == 6 && (to / 8 == 0))) {
            promotion = 3; // Assume queen promotion
            bitboards[fromBitboard] &= ~(1L << from);
            fromBitboard = (fromBitboard == 0 ? 4 : 10);
        }
        boolean enPassant = false;
        boolean castling = false;
        boolean doublePush = false;

        if (toBitboard != -1 && (getColor(toBitboard) != (getColor(fromBitboard)))) {
            bitboards[toBitboard] &= ~(1L << to); // Unset bit at to position if colors are unequal (take move)
        }
        bitboards[fromBitboard] &= ~(1L << from);
        bitboards[fromBitboard] |= (1L << to);
        updateCompositeBitboards();

        if ((fromBitboard == 0  || (fromBitboard == 6)) && ((Math.abs(from - to) / 8 == 2))) {
            doublePush = true;
        }
        if (toBitboard == -1) toBitboard = 15;
        Move mostRecent = new Move(from, to, fromBitboard, toBitboard, promotion, enPassant, castling, doublePush);
        moveHistory.add(mostRecent);
    }

    public void undoLatestMove() {
        Move mostRecent = moveHistory.get(moveHistory.size() - 1);
        moveHistory.remove(moveHistory.size() - 1);
        bitboards[mostRecent._piece] &= ~(1L << mostRecent._to);
        bitboards[mostRecent._piece] |= (1L << mostRecent._from);
        if (mostRecent._captured != 15) {
            bitboards[mostRecent._captured] |= (1L << mostRecent._to); // Undo capture
        }
        updateCompositeBitboards();
    }

    public boolean getColor(int bitboardIndex) {
        if (bitboardIndex == -1) { return false; }
        return ((0 <= bitboardIndex) && (bitboardIndex < 6));
    }

    public int formatMove(int from, int to) {
        checkBounds(from); checkBounds(to);

        int move = 0;
        move = move | from;
        move = (move | (to << 6));

        return move;
    }

    public boolean checkBounds(int position) {
        return !(position > 63 || position < 0);
    }

    private void setCheck(boolean isWhite, boolean value) {
        if (isWhite) whiteCheck = value; else blackCheck = value;
    }

    public void resetBoard() {
        for (int i = 0; i < 15; i++) {
            bitboards[i] = 0L;
        }

        // Set white and black bitboards to all starting position
        bitboards[0]  = 0x000000000000FF00L; // White pawns
        bitboards[1]  = 0x0000000000000042L; // White knights
        bitboards[2]  = 0x0000000000000024L; // White bishops
        bitboards[3]  = 0x0000000000000081L; // White rooks
        bitboards[4]  = 0x0000000000000008L; // White queen
        bitboards[5]  = 0x0000000000000010L; // White king

        bitboards[6]  = 0x00FF000000000000L; // Black pawns
        bitboards[7]  = 0x4200000000000000L; // Black knights
        bitboards[8]  = 0x2400000000000000L; // Black bishops
        bitboards[9]  = 0x8100000000000000L; // Black rooks
        bitboards[10] = 0x0800000000000000L; // Black queen
        bitboards[11] = 0x1000000000000000L; // Black king
        updateCompositeBitboards();

        castlingRights = 0b1111;
        whiteToMove = true;
        blackCheck = false;
        whiteCheck = false;
        halfMoves = 0; // Number of half-moves since the last pawn move or capture
        fullMoves = 1; // Total number of full moves (for PGN formatting)
        List<Integer> moveHistory = new ArrayList<>();
    }

    private void updateCompositeBitboards() {
        bitboards[12] = 0; bitboards[13] = 0; bitboards[14] = 0;
        for (int i = 0; i < 6; i++) { bitboards[12] |= bitboards[i]; } // Combine white pieces
        for (int i = 6; i < 12; i++) { bitboards[13] |= bitboards[i]; } // Combine black pieces
        bitboards[14] |= (bitboards[12] | bitboards[13]);
    }

    public void loadFEN(String fen) {
        // Clear all bitboards
        for (int i = 0; i < 15; i++) {
            bitboards[i] = 0L;
        }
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
                    case 'P': bitboards[0] |= (1L << square); break;
                    case 'N': bitboards[1] |= (1L << square); break;
                    case 'B': bitboards[2] |= (1L << square); break;
                    case 'R': bitboards[3] |= (1L << square); break;
                    case 'Q': bitboards[4] |= (1L << square); break;
                    case 'K': bitboards[5] |= (1L << square); break;
                    case 'p': bitboards[6] |= (1L << square); break;
                    case 'n': bitboards[7] |= (1L << square); break;
                    case 'b': bitboards[8] |= (1L << square); break;
                    case 'r': bitboards[9] |= (1L << square); break;
                    case 'q': bitboards[10] |= (1L << square); break;
                    case 'k': bitboards[11] |= (1L << square); break;
                }
                file++;
            }
        }

        // Set move number and turn
        fullMoves = Integer.parseInt(fullmoveStr);
        if ("b".equals(turn)) {
            whiteToMove = false;
        }
        halfMoves = Integer.parseInt(halfmoveStr);

        updateCompositeBitboards();
        inCheck(true); inCheck(false);
    }

    public List<Integer> inCheckmate(boolean isWhite) {
        HashMap<Integer, List<Integer>> moves = generatePlayerMoves(isWhite);
        List<Integer> savingMoves = new ArrayList<>();

        for (int piece : moves.keySet()) {
            List<Integer> pieceMoves = moves.get(piece);
            for (int move : pieceMoves) {
                movePiece(piece, move);
                if (!inCheck(isWhite)) { savingMoves.add(formatMove(piece,move)); }
                undoLatestMove();
            }
        }
        return savingMoves;
    }

    public boolean inCheck(boolean isWhite) {
        if ((playerThreatenedSquares(!isWhite) & bitboards[isWhite ? 5 : 11]) != 0) {
            setCheck(isWhite, true);
            return true;
        }
        setCheck(isWhite, false);
        return false;
    }

    public long playerThreatenedSquares(boolean isWhite) {
        long threatenedSquares = 0L;
        List<Integer> playerPieces =  getSetBits(bitboards[isWhite ? 12 : 13]);
        for (int piece : playerPieces) {
            threatenedSquares |= pieceThreatenedSquares(piece, isWhite);
        }

        return threatenedSquares;
    }

    public long pieceThreatenedSquares(int position, boolean isWhite) {
        long threatenedSquares = 0L;
        int pieceBitboard = getBitboardIndex(position);
        if (pieceBitboard != 0 && pieceBitboard != 6) {
            threatenedSquares |= generatePieceMoves(position, pieceBitboard);
        } else {
            int pawnDir = isWhite ? 1 : -1; // Direction pawn moves
            int testMove = position + 7 * pawnDir; // Left take

            if (((1L << testMove) & (isWhite ? NOT_H_FILE : NOT_A_FILE)) != 0) {
                threatenedSquares |= 1L << testMove;
            }

            testMove = position + 9 * pawnDir; // Right take
            if (((1L << testMove) & (isWhite ? NOT_A_FILE : NOT_H_FILE)) != 0) {
                threatenedSquares |= 1L << testMove;
            }
        }
        return threatenedSquares;
    }

    public HashMap<Integer, List<Integer>> generatePlayerMoves(boolean isWhite) {
        HashMap<Integer, List<Integer>> playerMoves = new HashMap<>();
        for (int piece : getSetBits(bitboards[isWhite ? 12 : 13])) {
            playerMoves.put(piece, getSetBits(generatePieceMoves(piece, getBitboardIndex(piece))));
        }
        return playerMoves;
    }

    // Generates all pseudo-legal moves at a certain position (checks for all conditions except check)
    public long generatePieceMoves(int position, int pieceBoard) {
        // System.out.println("[GENERATION] Generating moves for " + getPositionString(position));
        boolean whitePiece = pieceBoard < 6;
        long moves = 0L;
        long opponentBoard = bitboards[whitePiece ? 13 : 12];

        switch (pieceBoard) {
            // Pawns
            case 0, 6: {
                int pawnDir = whitePiece ? 1 : -1; // Direction pawn moves

                int testMove = position + 8 * pawnDir;
                if ((bitboards[14] & 1L << testMove) == 0) {
                    moves |= 1L << testMove;

                    // Check if pawn is on original square, if so, and next square free, can move two squares
                    if (((position / 8  == 1 ) && whitePiece) || ((position / 8 == 6) && !whitePiece)) {
                        testMove += 8 * pawnDir;
                        if ((bitboards[14] & 1L << testMove) == 0) moves |= 1L << testMove;
                    }
                }

                testMove = position + 7 * pawnDir; // Left take
                if (((1L << testMove) & (whitePiece ? NOT_H_FILE : NOT_A_FILE)) != 0 &&
                        (opponentBoard & (1L << testMove)) != 0) {
                    moves |= 1L << testMove;
                }

                testMove = position + 9 * pawnDir; // Right take
                if (((1L << testMove) & (whitePiece ? NOT_A_FILE : NOT_H_FILE)) != 0 &&
                        (opponentBoard & (1L << testMove)) != 0) {
                    moves |= 1L << testMove;
                }

                // TODO: Implement en passant
                break; }
            case 1, 7: {
                // Knight
                if (!kMoves.containsKey(position)) { // Check if position already defined in hashmap
                    generateKnightMoves(position);
                }
                long knightPositions = kMoves.get(position);

                moves |= (knightPositions & ~bitboards[14]);
                moves |= (knightPositions & opponentBoard);

                break; }
            case 2, 8: {
                // Bishop
                moves |= generateDiagonal(position, whitePiece);
                break; }
            case 3, 9: {
                // Rook
                moves |= generateOrthogonal(position, whitePiece);
                break; }
            case 4, 10: {
                // Queen
                moves |= generateQueenMoves(position, whitePiece);
                break; }
            case 5, 11: {
                // King
                moves |= generateKingMoves(position, whitePiece);
                break; }
            default:
                break;
        }
        StringBuilder output = new StringBuilder("[DEBUG] ");
        for (int i : getSetBits(moves)) {
            output.append(getPositionString(i) + " ");
        }
        output.append("found for " + getPositionString(position));
        // System.out.println(output);
        return moves;
    }

    public void generateKnightMoves(int position) {
        int[] offsets = {-17, -15, -10, -6, 6, 10, 15, 17};
        long legalMoves = 0L;
        int rank = position / 8;
        int file = position % 8;

        for (int offset : offsets) {
            int testMove = position + offset;
            if (!checkBounds(testMove)) continue;

            int rankDiff = Math.abs((testMove / 8) - rank);
            int fileDiff = Math.abs((testMove % 8) - file);

            if ((rankDiff == 2 && fileDiff == 1) || (rankDiff == 1 && fileDiff == 2)) {
                legalMoves |= 1L << testMove;
            }
        }

        kMoves.put(position, legalMoves);
    }

    public long generateKingMoves(int position, boolean whitePiece) {
        return generateDirection(position, whitePiece, new int[]{8, -8, 1, -1}, 1)
                | generateDirection(position, whitePiece, new int[]{7, -7, 9, -9}, 1);
    }

    public long generateQueenMoves(int position, boolean whitePiece) {
        return generateDirection(position, whitePiece, new int[]{8, -8, 1, -1}, 8)
                | generateDirection(position, whitePiece, new int[]{7, -7, 9, -9}, 8);
    }

    public long generateOrthogonal(int position, boolean whitePiece) {
        return generateDirection(position, whitePiece, new int[]{8, -8, 1, -1}, 8);
    }

    public long generateDiagonal(int position, boolean whitePiece) {
        return generateDirection(position, whitePiece, new int[]{7, -7, 9, -9}, 8);
    }

    private long generateDirection(int position, boolean whitePiece, int[] directions, int distance) {
        long legalMoves = 0L;
        int testMove = position;
        int rank = position / 8;
        int file = position % 8;
        long ownBoard = bitboards[whitePiece ? 12 : 13];
        long opponentBoard = bitboards[whitePiece ? 13 : 12];

        for (int dir : directions) {
            testMove = position;
            // Starting at piece
            for (int i = 0; i < distance; i++) {
                rank = testMove / 8;
                file = testMove % 8;
                testMove += dir;
                if (!checkBounds(testMove)) { break; }
                int rankDiff = Math.abs((testMove / 8) - rank);
                int fileDiff = Math.abs((testMove % 8) - file);

                if (rankDiff >= 2 || fileDiff >= 2) {
                    break;
                }
                if ((ownBoard & (1L << testMove)) != 0) {
                    break;
                }
                if ((opponentBoard & (1L << testMove)) != 0) {
                    legalMoves |= 1L << testMove; break;
                }

                legalMoves |= 1L << testMove;
            }
        }

        return legalMoves;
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
        String activeColor = whiteToMove ? "w" : "b";

        // Placeholder castling rights and en passant (can be customized later)
        StringBuilder castling = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            if ((castlingRights & (1 << i)) != 0) {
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

        fen.append(" ").append(activeColor)
                .append(" ").append(castling)
                .append(" ").append(enPassant)
                .append(" ").append(halfMoves)
                .append(" ").append(fullMoves);

        return fen.toString();
    }

    /*
    boolean checkBotMove() {
        boolean isWhiteTurn = moveNum % 2 == 0;

        // Method is called during current move, so need to check if opposite player is bot
        if (!isWhiteTurn && blackPlayer instanceof Bot_v2) {
            //while (true) {
                int[][] computerMove = ((Bot_v2) blackPlayer).calculateMove(this);
                int from = computerMove[0][0] * 8 + computerMove[0][1];
                int to = computerMove[1][0] * 8 + computerMove[1][1];
                if (handler.attemptMove(from, to, getBitboardIndex(from), false)) { // false for black
                    return true;
                }
            //}
        } else if (isWhiteTurn && whitePlayer instanceof Bot_v2) {
            int[][] computerMove = ((Bot_v2) whitePlayer).calculateMove(this);
            int from = computerMove[0][0] * 8 + computerMove[0][1];
            int to = computerMove[1][0] * 8 + computerMove[1][1];
            if (handler.attemptMove(from, to, getBitboardIndex(from), true)) { // true for white
                return true;
            }
        }
        return false;
    }*/

    public String displayBoardColors() {
        StringBuilder output = new StringBuilder();
        output.append("\nCurrent board:");
        String piece;

        for (int row = 0; row < 8; row++) {
            output.append("\n").append(whiteToMove ? 8 - row : row + 1).append(" ");
            for (int col = 0; col < 8; col++) {
                int squareIndex = (whiteToMove ? (7 - row) * 8 + col : row * 8 + col); // Flip row for correct orientation
                switch (getBitboardIndex(squareIndex)) {
                    case 0:  piece = "WP"; break;
                    case 1:  piece = "WN"; break;
                    case 2:  piece = "WB"; break;
                    case 3:  piece = "WR"; break;
                    case 4:  piece = "WQ"; break;
                    case 5:  piece = "WK"; break;
                    case 6:  piece = "BP"; break;
                    case 7:  piece = "BN"; break;
                    case 8:  piece = "BB"; break;
                    case 9:  piece = "BR"; break;
                    case 10: piece = "BQ"; break;
                    case 11: piece = "BK"; break;
                    default: piece = "  "; break;
                }
                output.append(piece).append(" ");
            }
        }
        output.append("\n  a  b  c  d  e  f  g  h");
        int score = calculateScore();
        output.append("\nAdvantage: ").append(score >= 0 ? "+" : "").append(score);
        output.append(whiteToMove ? "\nWhite to move\n" : "\nBlack to move\n");
        return output.toString();
    }

    public int calculateScore() {
        int score = 0;

        // Calculate the score for white pieces
        score += Long.bitCount(bitboards[0]); // White pawns
        score += Long.bitCount(bitboards[1]) * 3; // White knights
        score += Long.bitCount(bitboards[2]) * 3; // White bishops
        score += Long.bitCount(bitboards[3]) * 5; // White rooks
        score += Long.bitCount(bitboards[4]) * 9; // White queens

        // Calculate the score for black pieces (negative points)
        score -= Long.bitCount(bitboards[6]); // Black pawns
        score -= Long.bitCount(bitboards[7]) * 3; // Black knights
        score -= Long.bitCount(bitboards[8]) * 3; // Black bishops
        score -= Long.bitCount(bitboards[9]) * 5; // Black rooks
        score -= Long.bitCount(bitboards[10]) * 9; // Black queens

        if (score > 15) {
            score = 15;
        } else if (score < -15) {
            score = -15;
        } // Cap score at 15
        return score;
    }

    public int getBitboardIndex(int position) {
        checkBounds(position);
        for (int i = 0; i < 12; i++) {
            if ((bitboards[i] & (1L << position)) != 0) {
                return i;
            }
        }
        return -1;
    }

    public boolean getPieceColor(int position) {
        if ((bitboards[13] & (1L << position)) != 0) { return true; }
        else if ((bitboards[14] & (1L << position)) != 0) { return false; }
        throw new IllegalArgumentException("Empty square has no color");
    }

    public boolean getTurn() {
        return whiteToMove;
    }

    public static String getMoveString(int from, int to) {
        return getPositionString(from) + "/" + getPositionString(to);
    }

    public static String getPositionString(int position) { // Convert integer position to algebraic notation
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

    List<Integer> getSetBits(long in) {
        List<Integer> setBits = new ArrayList<>();
        for (int i = 0; in != 0; i++, in >>>= 1)
            if ((in & 1) != 0) setBits.add(i);
        return setBits;
    }

    public long getBitboard(int board) {
        return bitboards[board];
    }

    public long getWPieces() {
        return bitboards[12];
    }

    public long getBPieces() {
        return bitboards[13];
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

class Move {
    public int _to;
    public int _from;
    public int _piece;
    public int _captured;
    public int _promotion;
    public boolean _isEnPassant;
    public boolean _isCastling;
    public boolean _isDoublePush;

    public static final int FROM_MASK        = 0b000000_000000_000000_000000_000000111111;
    public static final int TO_MASK          = 0b000000_000000_000000_0000111111000000;
    public static final int PIECE_MASK       = 0b000000_000000_000000_1111000000000000;
    public static final int CAPTURED_MASK    = 0b000000_000000_0011110000000000000000;
    public static final int PROMOTION_MASK   = 0b000000_000000_1100000000000000000000;
    public static final int EN_PASSANT_MASK  = 0b000000_0000010000000000000000000000;
    public static final int CASTLING_MASK    = 0b000000_0000100000000000000000000000;
    public static final int DOUBLE_PUSH_MASK = 0b000000_0001000000000000000000000000;


    public Move(int from, int to, int piece, int captured, int promotion,
                boolean enPassant, boolean castling, boolean doublePush) {
        _to = to;
        _from = from;
        _piece = piece;
        _captured = captured;
        _promotion = promotion;
        _isEnPassant = enPassant;
        _isCastling = castling;
        _isDoublePush = doublePush;
    }

    public static int getFrom(int move) { return (move & FROM_MASK); }
    public static int getTo(int move) { return (move & TO_MASK) >>> 6; }
    public static int getPiece(int move) { return (move & PIECE_MASK) >>> 12; }
    public static int getCaptured(int move) { return (move & CAPTURED_MASK) >>> 16; }
    public static int getPromotion(int move) { return (move & PROMOTION_MASK) >>> 20; }
    public static boolean isEnPassant(int move) { return (move & EN_PASSANT_MASK) != 0; }
    public static boolean isCastling(int move) { return (move & CASTLING_MASK) != 0; }
    public static boolean isDoublePush(int move) { return (move & DOUBLE_PUSH_MASK) != 0; }
}