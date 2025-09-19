package bots;

import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;
import core.Player;
import core.GameLogic;

public class Bot_v1 implements Player {
    /*
    Chooses a legal move at random
    This bot is obviously terrible
     */
    private final GameLogic logic;
    private final boolean isWhite;
    final boolean isHuman = false;
    private String name = "Bot v1.3";
    private String dateCreated;
    private int evaluatedMoves = 0;

    public Bot_v1(GameLogic logic, boolean isWhite) {
        this.logic = logic;
        this.isWhite = isWhite;
        Calendar date = Calendar.getInstance();
        this.dateCreated = date.get(Calendar.MONTH) + "/" +
                date.get(Calendar.DAY_OF_MONTH) + "/"
                + date.get(Calendar.YEAR);
    }

    public int calculateMove() {
        List<Integer> intPieces = logic.getSetBits(isWhite ? logic.getWPieces() : logic.getBPieces());
        List<Integer> testMoves;
        List<Integer> legalMoves = new ArrayList<>();
        System.out.println("[BOT v1.3] Bot generating move for " + (isWhite ? "white" : "black"));

        for (Integer position : intPieces) { // Loop over all pieces
            testMoves = GameLogic.getSetBits(logic.generatePieceMoves(position, logic.getBitboardIndex(position)));

            int pretest = legalMoves.size();
            for (Integer testMove : testMoves) { // Loop over all moves piece can make
                if (logic.testMove(logic.formatMove(position, testMove))) {
                    legalMoves.add(logic.formatMove(position, testMove));
                }
                evaluatedMoves++;
            }
            /* System.out.println("[GENERATION] " + (legalMoves.size() - pretest) + " valid moves found for "
                    + GameLogic.getPositionString(position)); */
        }

        System.out.println("[BOT v1.3] Bot evaluated " + evaluatedMoves + " moves");
        int random = (int) (Math.random() * (legalMoves.size() - 1));
        return legalMoves.get(random);
    }
}
