import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

public class Bot_v2 {
    /*
    Basic minmax algorithm
    TODO : Unsure if moves are being checked as legal when generating
    TODO : Problems with finding correct amount of moves for each piece
    TODO : Need to be able to find highest value move
     */
    private final GameLogic logic;
    private final boolean isWhite;
    private int evaluatedMoves = 0;

    public Bot_v2(GameLogic logic, boolean isWhite) {
        this.logic = logic;
        this.isWhite = isWhite;
    }

    public int[][] calculateMove(GameLogic logic) { /*
        int depth = 3;
        HashMap<Long, Long> moves = logic.handler.generatePlayerMoves(isWhite);
        Set<Long> keys = moves.keySet();

        int bestEval = Integer.MIN_VALUE;
        int[] bestMove = {-1, -1};
        String originalFEN = logic.generateFEN();

        for (Long key : keys) {
            int start = Long.numberOfTrailingZeros(key);
            ArrayList<Integer> ends = GameLogic.getSetBitIndices(moves.get(key));
            if (ends.isEmpty()) continue;

            for (int end : ends) {
                logic.loadFEN(originalFEN);
                logic.handler.movePiece(MoveHandler.intToMove(start, end), isWhite);

                int score = minimax(logic.generateFEN(), depth - 1, true);

                if (score > bestEval) {
                    bestEval = score;
                    bestMove[0] = start;
                    bestMove[1] = end;
                }
            }
        }

        logic.loadFEN(originalFEN); // Go back to original board

        System.out.println("[BEST MOVE] "
                + GameLogic.getChessString(bestMove[0]) + "/" + GameLogic.getChessString(bestMove[1])
                + ", eval: " + bestEval);
        System.out.println("[BEST MOVE] Evaluated " + evaluatedMoves + " moves");

        return MoveHandler.intToMove(bestMove[0], bestMove[1]);
    }

    // If bot is playing as white, we are looking to maximize the score of white (so when generating white moves,
    // isMaximizing player is true)
    private int minimax(String originalFEN, int depth, boolean isMaximizingPlayer) {
        if (!this.isWhite) { isMaximizingPlayer = !isMaximizingPlayer; }

        if (depth == 0) {
            int score = logic.handler.calculateScore();
            System.out.println("[BOTTOM LAYER] Base case reached of score " + score);
            return score;
        }

        System.out.println("[NEW LAYER] Depth: " + depth + ", isMaximizingPlayer: " + isMaximizingPlayer);

        HashMap<Long, Long> moves = logic.handler.generatePlayerMoves(isMaximizingPlayer);
        Set<Long> keys = moves.keySet();

        int bestEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (Long key : keys) { // Each key is individual piece
            int intStart = Long.numberOfTrailingZeros(key);
            ArrayList<Integer> ends = GameLogic.getSetBitIndices(moves.get(key));
            if (ends.isEmpty()) continue;

            for (int intEnd : ends) { // Each end is every possible move that piece can make
                logic.loadFEN(originalFEN);

                if (logic.handler.inCheckMove(intStart, intEnd, logic.getColor(intStart))) {
                    evaluatedMoves++;
                    logic.handler.movePiece(MoveHandler.intToMove(intStart, intEnd), isMaximizingPlayer);

                    if (!logic.handler.inCheck(logic.getColor(intEnd))) {
                        System.out.println("[DEBUG] Moved: " + GameLogic.getChessString(intStart) + "/" + GameLogic.getChessString(intEnd));
                        int score = minimax(logic.generateFEN(), depth - 1, !isMaximizingPlayer);

                        if (isMaximizingPlayer) {
                            bestEval = Math.max(bestEval, score);
                        } else {
                            bestEval = Math.min(bestEval, score);
                        }
                    } else {
                        System.out.println("[DEBUG] Invalid move generated, in check after move");
                    }
                }
            }
        }

        return bestEval;
    */  return new int[][]{{-1,-1},{-1,-1}}; }
}
