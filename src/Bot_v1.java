import java.util.ArrayList;

public class Bot_v1 {
    /*
    Chooses a legal move at random
    This bot is obviously terrible
     */
    MoveHandler handler = null;

    public Bot_v1(GameLogic logic) {
        this.handler = new MoveHandler(logic);
    }
    public int[][] calculateMove(GameLogic logic) {
        ArrayList<Integer> intPieces = GameLogic.getSetBitIndices(logic.getBPieces());
        ArrayList<Integer> intMoves = new ArrayList<>();
        int position = 0;

        while (intMoves.isEmpty()) { // Keep regenerating until piece has a move it can make
            int random = (int) (Math.random() * intPieces.size());
            position = intPieces.get(random);
            if (logic.getBitboardIndex(position) == 0 || logic.getBitboardIndex(position) == 6) { continue; }
            long moves = handler.generatePieceMoves(1L << position, logic.getBitboardIndex(position));
            intMoves = GameLogic.getSetBitIndices(moves);
        }


        System.out.println("[GENERATION] " + intMoves.size() + " valid moves found");

        int random = (int) (Math.random() * intMoves.size());
        return new int[][]{{position / 8, position % 8}, {intMoves.get(random) / 8, intMoves.get(random) % 8}};
    }
}
