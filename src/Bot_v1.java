import java.util.ArrayList;

public class Bot_v1 {
    /*
    Chooses a legal move at random
    This bot is obviously terrible
     */
    private final GameLogic logic;
    private final boolean isWhite;

    public Bot_v1(GameLogic logic, boolean isWhite) {
        this.logic = logic;
        this.isWhite = isWhite;
    }
    public int[][] calculateMove(GameLogic logic) {/*
        ArrayList<Integer> intPieces = GameLogic.getSetBitIndices(isWhite ? logic.getWPieces(): logic.getBPieces());
        ArrayList<Integer> intMoves = new ArrayList<>();
        System.out.println("[GENERATION] Bot generating move for " + (isWhite ? "white" : "black"));
        int position = 0;

        while (true) { // Infinite loop, breaks when a valid move is found
            if (intPieces.isEmpty()) {
                return new int[][]{{-1,-1},{-1,-1}}; // No valid pieces to check
            }

            int random = (int) (Math.random() * intPieces.size());
            position = intPieces.get(random);
            long moves = logic.handler.generatePieceMoves(1L << position, logic.getBitboardIndex(position));
            intMoves = GameLogic.getSetBitIndices(moves);


            for (int i = 0; i < intMoves.size(); i++) {
                if (!logic.handler.inCheckMove(position, intMoves.get(i), isWhite)) {
                    GameLogic.setBit(moves, i, false);
                    intMoves.remove(i);
                    i--;
                }
            }

            boolean validMoveFound = !intMoves.isEmpty(); // Assume moves are valid unless proven otherwise

            if (!validMoveFound) {
                System.out.println("[GENERATION] " + intPieces.size() + " pieces left after removing "
                        + GameLogic.getChessString(intPieces.get(random)));
                intPieces.remove(random); // Remove piece and try again
                continue; // Restart the while loop
            }

            break; // A valid move is found, exit loop
        }

        System.out.println("[GENERATION] " + intMoves.size() + " valid moves found for " + GameLogic.getChessString(position));

        int random = (int) (Math.random() * intMoves.size());
        return new int[][]{{position / 8, position % 8}, {intMoves.get(random) / 8, intMoves.get(random) % 8}};
    */ return new int[][]{{-1,-1},{-1,-1}}; }
}
