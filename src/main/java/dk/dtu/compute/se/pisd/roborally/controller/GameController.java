/*
 *  This file is part of the initial project provided for the
 *  course "Project in Software Development (02362)" held at
 *  DTU Compute at the Technical University of Denmark.
 *
 *  Copyright (C) 2019, 2020: Ekkart Kindler, ekki@dtu.dk
 *
 *  This software is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; version 2 of the License.
 *
 *  This project is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this project; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 *
 */
package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.*;
import org.jetbrains.annotations.NotNull;

/**
 * ...
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 *
 */
public class GameController {

    final public Board board;

    public GameController(@NotNull Board board) {
        this.board = board;
    }

    /**
     * This is just some dummy controller operation to make a simple move to see something
     * happening on the board. This method should eventually be deleted!
     *
     * @param space the space to which the current player should move
     */
    public void moveCurrentPlayerToSpace(@NotNull Space space)  {
        // TODO DONE A6a: this method should be implemented for Assignment 6a:
        //   - the current player should be moved to the given space
        //     (if it is free())
        //   - and the current player should be set to the player
        //     following the current player
        //   - the counter of moves in the game should be increased by one
        //     if and when the player is moved (the counter and the status line
        //     message needs to be implemented at another place)


        if(space.getPlayer() == null) {
            Player currentPlayer = board.getCurrentPlayer();
            space.setPlayer(currentPlayer);

            int nextPlayerId = (board.getPlayerNumber(currentPlayer) + 1) % board.getPlayersNumber();
            board.setCurrentPlayer(board.getPlayer(nextPlayerId));

            board.setMoveCounter(board.getMoveCounter() + 1);
        }

    }

    /**
     * Starts a new programming phase: clears every player's program registers,
     * deals fresh command cards to each player, sets the phase to
     * {@link Phase#PROGRAMMING}, and resets the current player and register.
     */
    // XXX A6c
    public void startProgrammingPhase() {
        board.setPhase(Phase.PROGRAMMING);
        board.setCurrentPlayer(board.getPlayer(0));
        board.setStep(0);

        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player player = board.getPlayer(i);
            if (player != null) {
                for (int j = 0; j < Player.NO_REGISTERS; j++) {
                    CommandCardField field = player.getProgramField(j);
                    field.setCard(null);
                    field.setVisible(true);
                }
                for (int j = 0; j < Player.NO_CARDS; j++) {
                    CommandCardField field = player.getCardField(j);
                    field.setCard(generateRandomCommandCard());
                    field.setVisible(true);
                }
            }
        }
    }

    // XXX A6c
    private CommandCard generateRandomCommandCard() {
        Command[] commands = Command.values();
        int random = (int) (Math.random() * commands.length);
        return new CommandCard(commands[random]);
    }

    /**
     * Ends the programming phase and enters the activation phase. All program
     * fields except the first register are hidden; execution starts at
     * register 0 with the first player.
     */
    // XXX A6c
    public void finishProgrammingPhase() {
        makeProgramFieldsInvisible();
        makeProgramFieldsVisible(0);
        board.setPhase(Phase.ACTIVATION);
        board.setCurrentPlayer(board.getPlayer(0));
        board.setStep(0);
    }

    // XXX A6c
    private void makeProgramFieldsVisible(int register) {
        if (register >= 0 && register < Player.NO_REGISTERS) {
            for (int i = 0; i < board.getPlayersNumber(); i++) {
                Player player = board.getPlayer(i);
                CommandCardField field = player.getProgramField(register);
                field.setVisible(true);
            }
        }
    }

    // XXX A6c
    private void makeProgramFieldsInvisible() {
        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player player = board.getPlayer(i);
            for (int j = 0; j < Player.NO_REGISTERS; j++) {
                CommandCardField field = player.getProgramField(j);
                field.setVisible(false);
            }
        }
    }

    /**
     * Runs the whole activation phase through to the end (or until an
     * interactive card suspends execution).
     */
    // XXX A6c
    public void executePrograms() {
        board.setStepMode(false);
        continuePrograms();
    }

    /**
     * Executes a single step (one register for one player) and then pauses.
     */
    // XXX A6c
    public void executeStep() {
        board.setStepMode(true);
        continuePrograms();
    }

    // XXX A6c
    private void continuePrograms() {
        do {
            executeNextStep();
        } while (board.getPhase() == Phase.ACTIVATION && !board.isStepMode());
    }

    // XXX A6c
    // TODO DONE A6d: add the execution of the field actions at the right
    //      place in this method
    // TODO DONE A6e: implement the execution af an interactive card to
    //     this method (e.g. by switching to the PLAYER_INTERACTION phase
    //     at the right point)
    private void executeNextStep() {
        Player currentPlayer = board.getCurrentPlayer();
        if (board.getPhase() == Phase.ACTIVATION && currentPlayer != null) {
            int step = board.getStep();
            if (step >= 0 && step < Player.NO_REGISTERS) {
                CommandCard card = currentPlayer.getProgramField(step).getCard();
                if (card != null) {
                    Command command = card.command;

                    if (command.isInteractive()) {
                        board.setPhase(Phase.PLAYER_INTERACTION);
                        return;
                    }

                    executeCommand(currentPlayer, command);

                }
                advanceToNextPlayerOrStep(currentPlayer, step);
            } else {
                // this should not happen
                assert false;
            }
        } else {
            // this should not happen
            assert false;
        }
    }

    /**
     * Advances the turn to the next player for the current register. If the
     * current player is the last one, runs every field action on the board
     * once (end-of-register activation) and then either advances to the next
     * register or starts a fresh programming phase if all registers are done.
     *
     * @param currentPlayer the player who just finished their card
     * @param step the current register index
     */
    private void advanceToNextPlayerOrStep(Player currentPlayer, int step) {
        int nextPlayerNumber = board.getPlayerNumber(currentPlayer) + 1;
        if (nextPlayerNumber < board.getPlayersNumber()) {
            board.setCurrentPlayer(board.getPlayer(nextPlayerNumber));
        } else {
            // End of register: every player has played their card (or skipped
            // if empty). Activate all board elements once, per RoboRally rules.
            runFieldActionsForAllPlayers();

            step++;
            if (step < Player.NO_REGISTERS) {
                makeProgramFieldsVisible(step);
                board.setStep(step);
                board.setCurrentPlayer(board.getPlayer(0));
            } else {
                startProgrammingPhase();
            }
        }
    }

    /**
     * Resumes execution after the user has picked one option of an
     * interactive command card. The selected option is executed on the
     * current player, the turn advances normally, and the activation loop
     * continues unless we are in step mode.
     *
     * @param option the command chosen by the player in the interaction
     */
    public void executeCommandOptionAndContinue(@NotNull Command option) {
        Player currentPlayer = board.getCurrentPlayer();
        if (currentPlayer != null && board.getPhase() == Phase.PLAYER_INTERACTION) {
            board.setPhase(Phase.ACTIVATION);
            executeCommand(currentPlayer, option);

            advanceToNextPlayerOrStep(currentPlayer, board.getStep());

            if (!board.isStepMode()) {
                continuePrograms();
            }
        }
    }

    private void executeActions() {

    }

    /**
     * Activates field actions for each player's current space exactly once
     * per register (RoboRally rule: "board elements activate at the end of
     * each register"). Firing once guarantees termination even when
     * conveyor belts form a loop (e.g. a whirlpool).
     */
    private void runFieldActionsForAllPlayers() {
        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player p = board.getPlayer(i);
            if (p == null || p.getSpace() == null) continue;
            Space space = p.getSpace();
            for (FieldAction action : new java.util.ArrayList<>(space.getActions())) {
                action.doAction(this, space);
            }
        }
    }

    // XXX A6c
    private void executeCommand(@NotNull Player player, Command command) {
        if (player != null && player.board == board && command != null) {
            // XXX This is a very simplistic way of dealing with some basic cards and
            //     their execution. This should eventually be done in a more elegant way
            //     (this concerns the way cards are modelled as well as the way they are executed).

            switch (command) {
                case FORWARD -> this.moveForward(player);
                case RIGHT -> this.turnRight(player);
                case LEFT -> this.turnLeft(player);
                case FAST_FORWARD -> this.fastForward(player);
                // TODO DONE A6c: add the cases for the new commands BACK and UTURN to
                //     this case statement.
                case BACK -> this.back(player);
                case UTURN -> this.uTurn(player);
            }
        }
    }

    /**
     * Moves the given player one space forward in their current heading.
     * Walls on either side of the move are respected (the move is cancelled
     * if blocked). If another robot occupies the destination, the whole chain
     * of robots is pushed one space; if the last robot in the chain cannot
     * be pushed, the entire move is cancelled.
     *
     * @param player the player to move forward
     */
    // TODO DONE A6c: implement this method
    // TODO DONE A6d: support pushing a chain of robots; abort the whole move
    //      if the last robot in the chain is blocked by a wall or the edge.
    public void moveForward(@NotNull Player player) {
        if (player.board != board) {
            return;
        }
        Space currentSpace = player.getSpace();
        if (currentSpace == null) {
            return;
        }
        Heading heading = player.getHeading();
        Space newSpace = board.getNeighbour(currentSpace, heading);
        if (newSpace == null) {
            return;
        }
        try {
            moveToSpace(player, newSpace, heading);
        } catch (ImpossibleMoveException e) {
            // chain of robots is blocked; the whole move is cancelled
        }
    }

    /**
     * Recursively pushes any robot on {@code space} one step in
     * {@code heading}, then places {@code player} on {@code space}.
     * Throws {@link ImpossibleMoveException} if the chain of robots
     * cannot be shifted.
     */
    private void moveToSpace(@NotNull Player player, @NotNull Space space, @NotNull Heading heading) throws ImpossibleMoveException {
        Player other = space.getPlayer();
        if (other != null) {
            Space target = board.getNeighbour(space, heading);
            if (target == null) {
                throw new ImpossibleMoveException();
            }
            moveToSpace(other, target, heading);
        }
        player.setSpace(space);
    }

    /**
     * Attempts to push {@code player} one step in {@code heading}, recursively
     * pushing any robot already standing on the destination. Returns true if
     * the push succeeded, false if it was blocked by a wall or the board edge.
     */
    public boolean pushRobot(@NotNull Player player, @NotNull Heading heading) {
        Space from = player.getSpace();
        if (from == null || player.board != board) {
            return false;
        }
        Space target = board.getNeighbour(from, heading);
        if (target == null) {
            return false;
        }
        try {
            moveToSpace(player, target, heading);
            return true;
        } catch (ImpossibleMoveException e) {
            return false;
        }
    }

    /**
     * Moves the given player forward twice in a row. Each step independently
     * respects walls and pushes robots as described in {@link #moveForward}.
     *
     * @param player the player to move
     */
    // TODO DONE A6c: implement this method
    public void fastForward(@NotNull Player player) {
        this.moveForward(player);
        this.moveForward(player);
    }

    /**
     * Rotates the player 90° clockwise.
     *
     * @param player the player to turn
     */
    // TODO DONE A6c: implement this method
    public void turnRight(@NotNull Player player) {
        player.setHeading(player.getHeading().next());
    }

    /**
     * Rotates the player 90° counter-clockwise.
     *
     * @param player the player to turn
     */
    // TODO DONE A6c: implement this method
    public void turnLeft(@NotNull Player player) {
        player.setHeading(player.getHeading().prev());
    }

    /**
     * Moves the player one space backward without changing their heading,
     * implemented as U-turn, forward, U-turn.
     *
     * @param player the player to move backward
     */
    // TODO A6c: Add two methods for the new commands BACK and UTURN here.
    public void back(@NotNull Player player) {
        this.uTurn(player);
        this.moveForward(player);
        this.uTurn(player);
    }

    /**
     * Reverses the player's heading by 180°.
     *
     * @param player the player to turn around
     */
    public void uTurn(@NotNull Player player) {
        player.setHeading(player.getHeading().opposite());
    }

    /**
     * A method called when no corresponding controller operation is implemented yet.
     * This should eventually be removed.
     */
    public void notImplemented() {
        // XXX just for now to indicate that the actual method is not yet implemented
        assert false;
    }

}
