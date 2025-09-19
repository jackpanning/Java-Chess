package core;

public class HumanPlayer implements Player {
    private final boolean isWhite;
    private final boolean isHuman = true;
    private String name = null;
    private int avgRating = 0;

    public HumanPlayer(GameLogic logic, boolean isWhite, String name) {
        this.isWhite = isWhite;
        this.name = name;
    }
    public boolean isHuman() { return isHuman; }
}
