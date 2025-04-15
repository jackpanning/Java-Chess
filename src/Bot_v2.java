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

    public Bot_v2(GameLogic logic, boolean isWhite) {
        this.logic = logic;
        this.isWhite = isWhite;
    }

    public int[][] calculateMove(GameLogic logic) {
        minimax(logic.generateFEN(), 1, true);

        return new int[][]{{-1,-1}, {-1,-1}};
    }

    // If bot is playing as white, we are looking to maximize the score of white (so when generating white moves,
    // isMaximizing player is true)
    private int minimax(String originalFEN, int depth, boolean isMaximizingPlayer) {
        System.out.println("Depth: " + depth + ", isMaximizingPlayer: " + isMaximizingPlayer);

        HashMap<Long, Long> moves = logic.handler.generatePlayerMoves(isMaximizingPlayer);
        Set<Long> keys = moves.keySet();

        int bestEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (Long key : keys) {
            ArrayList<Integer> starts = GameLogic.getSetBitIndices(key);
            ArrayList<Integer> ends = GameLogic.getSetBitIndices(moves.get(key));
            if (starts.isEmpty() || ends.isEmpty()) continue;

            int intStart = starts.get(0);
            int intEnd = ends.get(0);

            logic.loadFEN(originalFEN);
            logic.handler.movePiece(MoveHandler.intToMove(intStart, intEnd), isMaximizingPlayer);
            System.out.println("[DEBUG] Moved: " + GameLogic.getChessString(intStart) + "/" + GameLogic.getChessString(intEnd));

            int eval;
            if (depth == 0) {
                int score = logic.handler.calculateScore();
                System.out.println("[DEBUG] Base case reached, board score: " + score + "\n");
                eval = score;
            } else {
                eval = minimax(logic.generateFEN(), depth - 1, !isMaximizingPlayer);
            }

            if (isMaximizingPlayer) {
                bestEval = Math.max(bestEval, eval);
            } else {
                bestEval = Math.min(bestEval, eval);
            }
        }

        return bestEval;
    }
}
