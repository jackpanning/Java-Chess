import java.util.*;

public class MoveHandler {
    /*
    Moves and positions are stored three ways: bitboards (as long values), integer positions, and tuples of (row,col)
    We need to be able to easily convert between these, but for bounds detection, tuples are often easiest to work with
     */
    GameLogic logic;
    Map<List<Integer>, int[][]> kMoves = new HashMap<>(); // Must be List<Integer> for hashmap keying

    public MoveHandler(GameLogic logic) {/*
        this.logic = logic;
        generateKnightMoves(new int[]{0, 1});
        generateKnightMoves(new int[]{0, 6});
        generateKnightMoves(new int[]{7, 1});
        generateKnightMoves(new int[]{7, 6});
    }

    public boolean attemptMove(int intStart, int intEnd, int pieceBitboard, boolean isWhite) {
        int[] arrStart = intToArray(intStart);
        int[] arrEnd = intToArray(intEnd);

        if (isLegalMove(arrStart, arrEnd, pieceBitboard)) {
            if (!inCheckMove(intStart, intEnd, isWhite)) {
                System.out.println("[DEBUG] Illegal move, puts current player into check");
                return false;
            }

            StringBuilder message = new StringBuilder();
            message.append("[MOVE] Successfully moved " + GameLogic.getChessString(intStart)
                    + " to " + GameLogic.getChessString(intEnd));
            if (takeMove(arrEnd, isWhite)) {
                int takeIndex = logic.getBitboardIndex(intEnd);
                logic.setBitboard(takeIndex, intEnd, false, isWhite);
                message.append(", take move");
            }
            movePiece(new int[][]{{intStart / 8, intStart % 8}, {intEnd / 8, intEnd % 8}}, isWhite); // Move to unoccupied square
            if (isWhite) { logic.whiteCheck = false; } else { logic.blackCheck = false; }
            System.out.println(message);

            StringBuilder threatenedMessage = new StringBuilder();
            threatenedMessage.append("[DEBUG] " + (isWhite ? "White" : "Black") + " threatening squares: ");
            for (int i : GameLogic.getSetBitIndices(threatenedSquares(isWhite))) {
                threatenedMessage.append(GameLogic.getChessString(i)).append(", ");
            }
            System.out.println(threatenedMessage);

            boolean opponentCheck = inCheck(!isWhite);
            if (opponentCheck && isWhite) {
                logic.blackCheck = true;
                System.out.println("[DEBUG] Black now in check");
            }
            else if (opponentCheck) {
                logic.whiteCheck = true;
                System.out.println("[DEBUG] White now in check");
            }

            System.out.println(logic.displayBoardColors());
            return true;
        }
        return false;
    }

    public boolean isLegalMove(int[] start, int[] end, int pieceBitboard) {
        boolean isWhite = pieceBitboard < 6; // True if white, false if black
        int endPosition = listToInt(Arrays.asList(end[0], end[1]));

        if (end[0] < 0 || end[0] > 7 || end[1] < 0 || end[1] > 7) {
            return false;
        }

        if (!squareFree(end) && !takeMove(end, isWhite)) {
            return false;
        }

        long possibleMoves = generatePieceMoves(1L << (start[0]*8+start[1]), pieceBitboard);

        // Check if the end position is a legal move
        return (possibleMoves & (1L << endPosition)) != 0;
    }


    public void movePiece(int[][] move, boolean isWhite) {
        int index = logic.getBitboardIndexArr(move[0]);
        int startPosition = move[0][0] * 8 + move[0][1];
        int endPosition = move[1][0] * 8 + move[1][1];

        if (!squareFree(move[1]) && logic.getColor(endPosition) == !isWhite) {
            logic.setBitboard(logic.getBitboardIndex(endPosition), endPosition, false, !isWhite);
        }
        logic.setBitboard(index, startPosition, false, isWhite);
        logic.setBitboard(index, endPosition, true, isWhite);
        logic.moveNum++;
    }



    public HashMap<Long, Long> generatePlayerMoves(boolean isWhite) {
        int numMoves = 0;
        HashMap<Long, Long> moves = new HashMap<>(); // Pawn, Knight, Bishop, Rook, Queen, King

        ArrayList<Integer> pieces = GameLogic.getSetBitIndices(isWhite ? logic.getWPieces() : logic.getBPieces());
        for (int piece : pieces) {
            long pieceMoves = generatePieceMoves(1L << piece, logic.getBitboardIndex(piece));
            moves.put(1L << piece, pieceMoves);
            numMoves += GameLogic.getSetBitIndices(pieceMoves).size();
        }
        System.out.println("[GENERATION] " + numMoves + " moves found for " + (isWhite ? "white" : "black"));

        return moves;
    }

    public int listToInt(List<Integer> list) {
        return list.get(0) * 8 + list.get(1);
    }

    public List<Integer> intToList(int value) {
        List<Integer> rowCol = new ArrayList<>();
        rowCol.add(value / 8);  // Row
        rowCol.add(value % 8);  // Column
        return rowCol;
    }

    public int[] intToArray(int value) {
        int[] rowCol = new int[2];
        rowCol[0] = value / 8;  // Row
        rowCol[1] = value % 8;  // Column
        return rowCol;
    }

    public static int[][] intToMove(int start, int end) {
        return new int[][]{{start / 8, start % 8}, {end / 8, end % 8}};
    }

    public List<Integer> longToList(long value) {
        int intPosition = GameLogic.getSetBitIndices(value).getFirst(); // Doesn't work if more than one bit set to 1

        List<Integer> rowCol = new ArrayList<>();
        rowCol.add(intPosition / 8);  // Row
        rowCol.add(intPosition % 8);  // Column
        return rowCol;
    }

    public void generateKnightMoves(int[] position) {
        // Possible knight move offset in format {row, col}
        int[][] directions = {
                {-2, -1}, {-2, 1}, {2, -1}, {2, 1},
                {-1, -2}, {-1, 2}, {1, -2}, {1, 2}
        };
        ArrayList<int[]> legalMoves = new ArrayList<>();

        for (int[] dir : directions) {
            int newRow = position[0] + dir[0];
            int newCol = position[1] + dir[1];

            // Check if the move is within board boundaries
            if ((newRow >= 0 & newRow < 8) && (newCol >= 0 & newCol < 8)) {
                legalMoves.add(new int[]{newRow, newCol});
            }
        }

        // Add generated moves to hashmap with key int[]{row, col}
        this.kMoves.put(Arrays.asList(position[0], position[1]), legalMoves.toArray(new int[0][]));
    }

    public boolean checkObstructions(int[] start, int[] end) {
        int vDist = end[0] - start[0];
        int hDist = end[1] - start[1];
        int unitVDist = (end[0] - start[0]) / Math.abs(vDist);
        int unitHDist = (end[1] - start[1]) / Math.abs(hDist);
        int[] direction = new int[]{unitVDist, unitHDist};

         for (int i = 1; i < Math.max(Math.abs(vDist) - 1, Math.abs(hDist)); i++) {
             start[0] += direction[0]; start[1] += direction[1];
             if (!squareFree(start)) { return false; }
         }
         return true;
    }



    public boolean squareFree(int[] position) {
        if ((position[0] * 8 + position[1]) > 63 || position[0] * 8 + position[1] < 0) return false;
        return !(GameLogic.getBitAtIndex(logic.getWPieces(), (position[0] * 8 + position[1]))
                | (GameLogic.getBitAtIndex(logic.getBPieces(), (position[0] * 8 + position[1]))));
    }

    public boolean takeMove(int[] position, boolean isWhite) {
        if (isWhite) { return (GameLogic.getBitAtIndex(logic.getBPieces(), (position[0] * 8 + position[1]))); }
        else { return (GameLogic.getBitAtIndex(logic.getWPieces(), (position[0] * 8 + position[1]))); }
    }

    private int moveDistance(int[] start, int[] end, int direction) {
        // Should have realized sooner but [row, col] format means positions are essentially [y,x] instead of [x,y]
        // 0: Horizontal difference
        // 1: Vertical
        // 2: Diagonal (only works as intended if perfect diagonal, ie abs(horizontalDist) == abs(verticalDist))
        return switch (direction) {
            // Horizontal difference
            case 0 -> end[1] - start[1];
            // Vertical
            case 1 -> end[0] - start[0];
            // Diagonal (only works as intended if perfect diagonal, ie abs(horizontalDist) == abs(verticalDist))
            case 2 -> (Math.abs(end[0] - start[0]) + Math.abs(end[1] - start[1])) / 2;
            default -> 0;
        };
    }

    // Method to calculate the score of the game


    public long threatenedSquares(boolean isWhite) {
        long masterBitboard = isWhite ? logic.getWPieces() : logic.getBPieces();
        long threatenedSquares = 0L;
        ArrayList<Integer> intPieces = GameLogic.getSetBitIndices(masterBitboard);

        for (int i = 0; i < intPieces.size(); i++) {
            int currBitboardIndex = logic.getBitboardIndex(intPieces.get(i));
            long currBitboard = 1L << intPieces.get(i);
            // System.out.println("[DEBUG] Checking take moves for " + GameLogic.getChessString(intPieces.get(i)));

            if (currBitboardIndex == 0 || currBitboardIndex == 6) {
                if (intPieces.get(i)/8 == (intPieces.get(i)+1)/8) { threatenedSquares = threatenedSquares | (1L << intPieces.get(i)+9); }
                if (intPieces.get(i)/8 == (intPieces.get(i)-1)/8) { threatenedSquares = threatenedSquares | (1L << intPieces.get(i)+7); }
            } else {
                threatenedSquares = threatenedSquares | generatePieceMoves(currBitboard, currBitboardIndex);
            }
        }

        return threatenedSquares;
    }

    public boolean inCheck(boolean isWhite) {
        long overlap = isWhite ? logic.getBitboard(5) & threatenedSquares(false) : logic.getBitboard(11) & threatenedSquares(true);
        if (overlap == 0) {
            return false;
        }
        return (overlap & (overlap - 1)) == 0;
    }

    public boolean inCheckMove(int intStart, int intEnd, boolean isWhite) {
        // Assumes current player is attempting to make a move while in check
        // isWhite true means white is in check, false means black is in check
        int index = logic.getBitboardIndex(intStart);
        int takeBitboard = -1;
        boolean attemptTake = ((isWhite && logic.whiteCheck) || (!isWhite && logic.blackCheck)
                && takeMove(new int[]{intEnd/8, intEnd%8}, isWhite));

        // Change bitboards and then check if still in check
        if (attemptTake) {
            // If we're trying to get out of check by taking, save position so we can undo
            System.out.println("[DEBUG] Attempting take to get out of check");
            takeBitboard = logic.getBitboardIndex(intEnd);
            if (takeBitboard != -1) { logic.setBitboard(takeBitboard, intEnd, false, !isWhite); }
        }
        logic.setBitboard(index, intStart, false, isWhite);
        logic.setBitboard(index, intEnd, true, isWhite);
        long overlap = isWhite ? logic.getBitboard(5) & threatenedSquares(false)
                : logic.getBitboard(11) & threatenedSquares(true);

        // Undo the tested move
        logic.setBitboard(index, intStart, true, isWhite);
        logic.setBitboard(index, intEnd, false, isWhite);
        if (takeBitboard >= 0 && takeBitboard < 12) {
            logic.setBitboard(takeBitboard, intEnd, true, !isWhite);
        }
        if (attemptTake) { System.out.println((overlap == 0) ? "[DEBUG] Take succeeded, no longer in check"
                : "[DEBUG] Take failed, still in check"); }
        return overlap == 0; // Returns true if move gets player out of check, false otherwise
        */
    }
}

