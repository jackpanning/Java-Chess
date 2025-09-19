package core;

public class Move {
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