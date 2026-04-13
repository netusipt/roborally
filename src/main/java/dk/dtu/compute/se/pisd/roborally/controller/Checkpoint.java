package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.Phase;
import dk.dtu.compute.se.pisd.roborally.model.Player;
import dk.dtu.compute.se.pisd.roborally.model.Space;

/**
 * A field action that rewards a player for landing on the space, provided
 * they have already collected every checkpoint with a lower number. When the
 * checkpoint flagged as {@code last} is collected, the board is put into the
 * {@link Phase#FINISHED} phase with the player recorded as the winner.
 */
public class Checkpoint extends FieldAction{

    private int number;

    private boolean last;

    public Checkpoint(int number) {
        this.number = number;
    }

    /**
     * Awards this checkpoint to the player standing on {@code space}, provided
     * they have already collected every lower-numbered checkpoint. If this is
     * the final checkpoint, the game ends with that player as the winner.
     *
     * @return always {@code false}: the checkpoint does not move the player
     */
    @Override
    public boolean doAction(GameController gameController, Space space) {
        Player player = space.getPlayer();
        if (player != null && player.getNumOfCheckpoints() + 1 == number) {
            player.setNumOfCheckpoints(player.getNumOfCheckpoints() + 1);
            if (last) {
                space.board.setWinner(player);
                space.board.setPhase(Phase.FINISHED);
            }
        }
        return false;
    }

    /**
     * @return the order number of this checkpoint (starting from 1)
     */
    public int getNumber() {
        return this.number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    /**
     * @return true if this is the final checkpoint on the board — collecting
     *         it in order wins the game
     */
    public boolean isLast() {
        return last;
    }

    /**
     * Marks this checkpoint as the last one on the board. The
     * {@link BoardFactory} sets this when constructing the board.
     */
    public void setLast(boolean last) {
        this.last = last;
    }
}
