package core;

import java.util.*;

public class TextBasedHandler {
    private GameLogic logic;

    public TextBasedHandler(GameLogic logic) {
        this.logic = logic;
    }

    public boolean parseInput(String input) {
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

        // Ensure input chars are either numeric or alphabetic
        input = input.replaceAll(" ", ""); // Remove expected space in position 2
        for (int i = 0; i < input.length(); i++) {
            if (!Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9).contains(Character.getNumericValue(input.charAt(i))) && !Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h").contains(String.valueOf(input.charAt(i)))) {
                System.out.println("[ILLEGAL INPUT] Incorrect format");
                return false;
            }
        }

        String startPosition = String.valueOf(input.charAt(0)) + input.charAt(1);
        String endPosition = String.valueOf(input.charAt(2)) + input.charAt(3);

        int from = getChessInt(startPosition, fileToIndex, rankToIndex);
        int to = getChessInt(endPosition, fileToIndex, rankToIndex);

        if (logic.inputMove(logic.formatMove(from, to))) {
            System.out.println(logic.displayBoardColors());
            return true;
        }
        return false;
    }

    public void processInputLoop() {
        System.out.println(logic.displayBoardColors());
        Scanner scanner = new Scanner(System.in);
        boolean textInput = true;

        while (textInput) {
            boolean whiteTurn = logic.getTurn();

            String input = scanner.nextLine();
            if (Objects.equals(input, "-1")) {
                textInput = false;
            } else if (Objects.equals(input, "moves")) {
                System.out.print(printPlayerMoves(whiteTurn));
            } else if (Objects.equals(input, "threatening")) {
                System.out.println(printThreatenedSquares(whiteTurn));
            } else if (Objects.equals(input, "threatened")) {
                System.out.println(printThreatenedSquares(!whiteTurn));
            } else if (!Objects.equals(input, null)) {
                parseInput(input);
            }
        }
    }

    private String printPlayerMoves(boolean whiteTurn) {
        HashMap<Integer, List<Integer>> playerMoves = logic.generatePlayerMoves(whiteTurn);
        StringBuilder output = new StringBuilder();

        for (int piece : playerMoves.keySet()) {
            output.append("[VALID MOVES] ");
            output.append(GameLogic.getPositionString(piece)).append(" can make: ");
            List<Integer> pieceMoves = playerMoves.get(piece);
            for (int move : pieceMoves) {
                output.append(GameLogic.getPositionString(move)).append(", ");
            }
            output.append("\n");
        }

        return output.toString();
    }

    private String printThreatenedSquares(boolean whiteTurn) {
        long threatenedSquares = logic.playerThreatenedSquares(whiteTurn);
        StringBuilder output = new StringBuilder();

        output.append("[" + (whiteTurn ? "WHITE" : "BLACK") + " THREATENING] ");
        for (int square : logic.getSetBits(threatenedSquares)) {
            output.append(GameLogic.getPositionString(square)).append(", ");
        }

        return output.toString();
    }

    private int getChessInt(String position, HashMap<Character, Integer> fileToIndex, HashMap<Character, Integer> rankToIndex) {
        char file = position.charAt(0);
        char rank = position.charAt(1);
        return rankToIndex.get(rank) + fileToIndex.get(file);
    }
}
