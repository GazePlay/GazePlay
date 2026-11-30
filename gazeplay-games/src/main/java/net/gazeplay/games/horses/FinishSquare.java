package net.gazeplay.games.horses;


import net.gazeplay.components.Position;

/**
 * The last square of the final path: the pawn reaching it wins.
 */
public class FinishSquare extends Square {

    /**
     * Creates the last square of a final path, at a position of the board.
     */
    public FinishSquare(Position pawnPosition, Horses game) {
        super(pawnPosition, game);
    }

    @Override
    public void pawnLands(Pawn pawn) {
        game.win(pawn);
    }
}
