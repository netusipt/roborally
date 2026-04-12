package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.Phase;
import dk.dtu.compute.se.pisd.roborally.model.Player;
import dk.dtu.compute.se.pisd.roborally.model.Space;

public class Checkpoint extends FieldAction{

    private int number;

    private boolean last;

    public Checkpoint(int number) {
        this.number = number;
    }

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

    public int getNumber() {
        return this.number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }
}
