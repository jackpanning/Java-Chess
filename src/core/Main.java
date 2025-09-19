package core;

import bots.*;
import gui.ChessGUI;

public class Main {
    private static GameLogic logic = new GameLogic();
    public static void main(String[] args) {
        boolean runGUI = true;

        // --- Player Setup ---
        // Uncomment/comment players as needed for different game configurations.
        Player player1 = new HumanPlayer(logic, true, "Jack"); // White player
        // Player player2 = new Bot_v2(logic, false); // Black bot
        //Player player1 = new Bot_v2(logic, true); // White bot
        Player player2 = new Bot_v2(logic, false); // Black bot

        logic.setPlayers(player1, player2);
        logic.checkBotMove();

        if (runGUI) {
            ChessGUI window = new ChessGUI(1280, 720);
            window.setUpGUI(logic);
        } else {
            TextBasedHandler game = new TextBasedHandler(logic);
            game.processInputLoop();
        }
    }
}