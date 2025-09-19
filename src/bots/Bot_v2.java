package bots;

import java.util.*;
import java.util.Random;
import core.*;

public class Bot_v2 implements Player {
    /*
    Basic minmax algorithm
     */
    private final GameLogic logic;
    private final boolean isWhite;
    private String name = "Bot v2.3";
    private String dateCreated;
    private int evaluatedMoves = 0;
    private Random rand = new Random();

    public Bot_v2(GameLogic logic, boolean isWhite) {
        this.logic = logic;
        this.isWhite = isWhite;
        Calendar date = Calendar.getInstance();
        this.dateCreated = date.get(Calendar.MONTH) + "/" +
                date.get(Calendar.DAY_OF_MONTH) + "/"
                + date.get(Calendar.YEAR);
    }

    public int calculateMove() {
        int depth = 2; // Number of half-moves searched
        evaluatedMoves = 0;
        System.out.println("[" + name + "] Bot generating move for " + (isWhite ? "white" : "black"));

        String originalFEN = logic.generateFEN();
        GameLogic newLogic = setupLogicFromFEN(originalFEN);
        MoveEval bestEval = minimax(originalFEN, depth, isWhite, newLogic);

        Move firstMove = bestEval.moveHistory.getLast();
        return logic.formatMove(firstMove._from, firstMove._to);
    }

    // If bot is playing as white, we are looking to maximize the score of white (so when generating white moves,
    // isMaximizing player is true)
    private MoveEval minimax(String originalFEN, int depth, boolean isWhiteTurn, GameLogic logic) {
        HashMap<Integer, List<Integer>> movesSet = logic.generatePlayerMoves(isWhiteTurn);
        Set<Integer> pieces = movesSet.keySet();
        MoveEval bestEval = new MoveEval(0, isWhiteTurn ? Float.NEGATIVE_INFINITY : Float.POSITIVE_INFINITY, null);

        // Search tree of all possible moves
        for (int start : pieces) {
            List<Integer> ends = movesSet.get(start);
            if (ends.isEmpty()) continue;

            for (int end : ends) {
                GameLogic newLogic = setupLogicFromFEN(originalFEN);
                if (!newLogic.testMove(newLogic.formatMove(start, end))) continue;
                newLogic.movePiece(start, end, true);
                newLogic.whiteToMove = !newLogic.whiteToMove;

                MoveEval currEval;
                if (depth <= 1) {
                    currEval = new MoveEval(logic.formatMove(start, end), newLogic.calculateScore(), newLogic.moveHistory.getLast());
                    if ((!isWhiteTurn && newLogic.blackCheck) || (isWhiteTurn && newLogic.whiteCheck)) {
                        currEval.eval += (isWhiteTurn ? 5 : -5);

                        if (newLogic.inCheckmate(!isWhiteTurn).isEmpty()) {
                            currEval.eval += (isWhiteTurn ? 999 : -999);
                        }
                    }
                } else {
                    GameLogic clonedLogic = setupLogicFromFEN(newLogic.generateFEN());
                    currEval = minimax(clonedLogic.generateFEN(), depth - 1, clonedLogic.whiteToMove, clonedLogic);
                    currEval.addMove(newLogic.moveHistory.getLast());
                }
                currEval.eval += rand.nextFloat() / 5 - 0.1; // Random variation
                evaluatedMoves += 1;

                if ((isWhiteTurn && (currEval.eval > bestEval.eval))
                        || (!isWhiteTurn && (currEval.eval < bestEval.eval))) {
                    bestEval = currEval;
                }
            }
        }

        return bestEval;
    }

    private String logMove(MoveEval eval) {
        StringBuilder output = new StringBuilder();
        output.append("[" + name + "] Found "
                + GameLogic.getPositionString(eval.move & 63) + "/"
                + GameLogic.getPositionString((eval.move & 4032) >>> 6));
        output.append("\n[" + name + "] Evaluated " + evaluatedMoves + " moves");
        for (Move move : eval.moveHistory) { // Trace moves
            output.append(((move._piece < 6) ? "W " : "B ") + GameLogic.getMoveString(move._from, move._to) + " ");
        }
        return output.toString();
    }

    private GameLogic setupLogicFromFEN(String fen) {
        GameLogic clonedLogic = new GameLogic();
        clonedLogic.loadFEN(fen);
        clonedLogic.setPlayers(new HumanPlayer(clonedLogic, true, "bot1"),
                new HumanPlayer(clonedLogic, false, "bot2"));
        return clonedLogic;
    }

    private static class MoveEval {
        int move;
        float eval;
        public List<Move> moveHistory;

        public MoveEval(int move, float eval, Move lastMove) {
            this.move = move;
            this.eval = eval;
            this.moveHistory = new ArrayList<>();
            moveHistory.add(lastMove);
        }

        public void addMove(Move move) {
            this.moveHistory.add(move);
        }
    }
}