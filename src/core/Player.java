package core;

public interface Player {
    final GameLogic logic = null;
    final boolean isWhite = false;
    final boolean isHuman = false;
    final String name = null;
    default boolean getColor() { return isWhite; }
    default boolean isHuman() { return isHuman; }
    default int calculateMove() { return 0; } // Only implemented iff bot
}
