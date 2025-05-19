import java.util.*;

// TODO: Work on minimax function
public class Main {
    public static GameLogic logic = new GameLogic();
    public static void main(String[] args) {
        boolean runGUI = true;

        /*Bot_v2 whiteBot = new Bot_v2(logic, true);
        Bot_v1 blackBot = new Bot_v1(logic, false);
        logic.setPlayers(whiteBot, "user");*/

        if (runGUI) {
            ChessGUI window = new ChessGUI(1280, 720);
            window.setUpGUI(logic);
        } else {
            TextBasedHandler game = new TextBasedHandler(logic);
            game.processInputLoop();
        }
    }
}