import java.util.*;

// TODO: Work on minimax function
public class Main {
    public static GameLogic logic = new GameLogic();
    public static void main(String[] args) {
        boolean runGUI = false;
        boolean textInput = !runGUI;

        if (runGUI) {
            ChessGUI window = new ChessGUI(1280, 720);
            window.setUpGUI(logic);
        }

        Bot_v2 whiteBot = new Bot_v2(logic, true);
        Bot_v1 blackBot = new Bot_v1(logic, false);
        logic.setPlayers(whiteBot, "user");
        logic.checkBotMove();

        while (textInput) {
            Scanner scanner = new Scanner(System.in);
            boolean whiteTurn = logic.moveNum % 2 == 0;
            if (!logic.checkBotMove()) {
                String input = scanner.nextLine();
                if (Objects.equals(input, "-1")) {
                    textInput = false;
                } else {
                    logic.parseInput(input);
                }
            }
        }
    }
}