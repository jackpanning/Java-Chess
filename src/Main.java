import java.util.*;

public class Main {
    public static GameLogic logic = new GameLogic();
    public static void main(String[] args) {
        boolean runGUI = false;
        boolean computerPlayer = true;
        boolean textInput = !runGUI;

        Bot_v1 player = new Bot_v1(logic);

        while (textInput) {
            Scanner scanner = new Scanner(System.in);
            boolean whiteTurn = logic.moveNum % 2 == 0;
            if (computerPlayer & !whiteTurn) {
                logic.movePiece(player.calculateMove(logic));
                System.out.println(logic.displayBoardColors());
            } else {
                String input = scanner.nextLine();
                if (Objects.equals(input, "-1")) {
                    textInput = false;
                } else if (Objects.equals(input, "0")) {
                    computerPlayer = true;
                    System.out.println(logic.displayBoardColors());
                } else {
                    if (logic.parseInput(input)) {
                        System.out.println(logic.displayBoardColors());
                    }
                }
            }
        }

        /*if (runGUI) {
            ChessGUI window = new ChessGUI(1280, 720);
            window.setUpGUI();
        }*/
    }
}