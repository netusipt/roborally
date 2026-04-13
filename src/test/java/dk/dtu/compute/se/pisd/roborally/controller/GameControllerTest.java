package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.Board;
import dk.dtu.compute.se.pisd.roborally.model.Command;
import dk.dtu.compute.se.pisd.roborally.model.CommandCard;
import dk.dtu.compute.se.pisd.roborally.model.Heading;
import dk.dtu.compute.se.pisd.roborally.model.Phase;
import dk.dtu.compute.se.pisd.roborally.model.Player;
import dk.dtu.compute.se.pisd.roborally.model.Space;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameControllerTest {

    private final int TEST_WIDTH = 8;
    private final int TEST_HEIGHT = 8;

    private GameController gameController;

    @BeforeEach
    void setUp() {
        Board board = new Board(TEST_WIDTH, TEST_HEIGHT);
        gameController = new GameController(board);
        for (int i = 0; i < 6; i++) {
            Player player = new Player(board, null,"Player " + i);
            board.addPlayer(player);
            player.setSpace(board.getSpace(i, i));
            player.setHeading(Heading.values()[i % Heading.values().length]);
        }
        board.setCurrentPlayer(board.getPlayer(0));
    }

    @AfterEach
    void tearDown() {
        gameController = null;
    }

    /**
     * Test for Assignment 6a (can be deleted later once Assignment 6a was shown to the teacher)
     */
    @Test
    void testV1() {
        Board board = gameController.board;

        Player player1 = board.getCurrentPlayer();
        Player player2 = board.getPlayer(1);
        gameController.moveCurrentPlayerToSpace(board.getSpace(0, 4));

        Assertions.assertEquals(player1, board.getSpace(0, 4).getPlayer(), "Player " + player1.getName() + " should be on Space (0,4)!");
        Assertions.assertNull(board.getSpace(0, 0).getPlayer(), "Space (0,0) should be empty!");
        Assertions.assertEquals(player2, board.getCurrentPlayer(), "Current player should be " + player2.getName() +"!");
    }

    // ---------- A6a: move counter ----------

    @Test
    void moveCounterIncrementsOnMove() {
        Board board = gameController.board;
        int before = board.getMoveCounter();
        gameController.moveCurrentPlayerToSpace(board.getSpace(0, 4));
        Assertions.assertEquals(before + 1, board.getMoveCounter(), "Move counter should have increased by one.");
    }

    @Test
    void moveCurrentPlayerToOccupiedSpaceIsIgnored() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        int before = board.getMoveCounter();
        // (1,1) is occupied by Player 1
        gameController.moveCurrentPlayerToSpace(board.getSpace(1, 1));
        Assertions.assertEquals(current, board.getSpace(0, 0).getPlayer(), "Current player should still be on (0,0)!");
        Assertions.assertEquals(before, board.getMoveCounter(), "Move counter should not change for an ignored move.");
    }

    // ---------- A6c: basic commands ----------

    @Test
    void moveForward() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        // Player 0 at (0,0) heading SOUTH
        gameController.moveForward(current);

        Assertions.assertEquals(current, board.getSpace(0, 1).getPlayer(), "Player should be on (0,1) after forward.");
        Assertions.assertNull(board.getSpace(0, 0).getPlayer(), "Old space (0,0) should be empty.");
        Assertions.assertEquals(Heading.SOUTH, current.getHeading(), "Heading should remain SOUTH.");
    }

    @Test
    void moveForwardBlockedByWall() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer(); // Player 0 at (0,0) SOUTH
        // wall on the south side of (0,0) blocks the move
        board.getSpace(0, 0).getWalls().add(Heading.SOUTH);

        gameController.moveForward(current);

        Assertions.assertEquals(current, board.getSpace(0, 0).getPlayer(), "Player should not have moved through the wall.");
        Assertions.assertNull(board.getSpace(0, 1).getPlayer(), "Target space (0,1) should be empty.");
    }

    @Test
    void fastForwardMovesTwoSpaces() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer(); // (0,0) SOUTH
        gameController.fastForward(current);
        Assertions.assertEquals(current, board.getSpace(0, 2).getPlayer(), "Fast forward should advance two spaces.");
    }

    @Test
    void turnRightRotatesClockwise() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        current.setHeading(Heading.NORTH);
        gameController.turnRight(current);
        Assertions.assertEquals(Heading.EAST, current.getHeading(), "Right from NORTH should be EAST.");
    }

    @Test
    void turnLeftRotatesCounterClockwise() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        current.setHeading(Heading.NORTH);
        gameController.turnLeft(current);
        Assertions.assertEquals(Heading.WEST, current.getHeading(), "Left from NORTH should be WEST.");
    }

    @Test
    void uTurnReversesHeading() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        current.setHeading(Heading.SOUTH);
        gameController.uTurn(current);
        Assertions.assertEquals(Heading.NORTH, current.getHeading(), "UTurn from SOUTH should face NORTH.");
    }

    @Test
    void backMovesOppositeWithoutChangingHeading() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer(); // (0,0) SOUTH
        // Move current somewhere safer so back isn't blocked
        current.setSpace(board.getSpace(4, 4));
        // free up (4,4) neighbours: remove player 4 from (4,4) first — setSpace already did.
        // NORTH of (4,4) is (4,3) which is empty — but player 3 is at (3,3), fine.
        gameController.back(current);
        Assertions.assertEquals(current, board.getSpace(4, 3).getPlayer(), "Back should move one space opposite of heading.");
        Assertions.assertEquals(Heading.SOUTH, current.getHeading(), "Back should not change heading.");
    }

    // ---------- A6d: pushing robots ----------

    @Test
    void moveForwardPushesSingleRobot() {
        Board board = gameController.board;
        Player pusher = board.getPlayer(0); // (0,0) SOUTH
        Player pushed = board.getPlayer(1);
        // Place the pushed robot directly ahead of the pusher
        pushed.setSpace(board.getSpace(0, 1));

        gameController.moveForward(pusher);

        Assertions.assertEquals(pusher, board.getSpace(0, 1).getPlayer(), "Pusher should occupy (0,1).");
        Assertions.assertEquals(pushed, board.getSpace(0, 2).getPlayer(), "Pushed robot should have moved to (0,2).");
    }

    @Test
    void moveForwardPushesChainOfRobots() {
        Board board = gameController.board;
        Player p0 = board.getPlayer(0); // (0,0) SOUTH
        Player p1 = board.getPlayer(1);
        Player p2 = board.getPlayer(2);
        p1.setSpace(board.getSpace(0, 1));
        p2.setSpace(board.getSpace(0, 2));

        gameController.moveForward(p0);

        Assertions.assertEquals(p0, board.getSpace(0, 1).getPlayer(), "p0 should be at (0,1).");
        Assertions.assertEquals(p1, board.getSpace(0, 2).getPlayer(), "p1 should be at (0,2).");
        Assertions.assertEquals(p2, board.getSpace(0, 3).getPlayer(), "p2 should be at (0,3).");
    }

    @Test
    void moveForwardChainBlockedByWallCancelsWholeMove() {
        Board board = gameController.board;
        Player p0 = board.getPlayer(0); // (0,0) SOUTH
        Player p1 = board.getPlayer(1);
        p1.setSpace(board.getSpace(0, 1));
        // wall on south of (0,1) blocks p1 from being pushed further
        board.getSpace(0, 1).getWalls().add(Heading.SOUTH);

        gameController.moveForward(p0);

        Assertions.assertEquals(p0, board.getSpace(0, 0).getPlayer(), "p0 should stay at (0,0) when chain is blocked.");
        Assertions.assertEquals(p1, board.getSpace(0, 1).getPlayer(), "p1 should stay at (0,1) when chain is blocked.");
    }

    // ---------- A6d: ConveyorBelt ----------

    @Test
    void conveyorBeltMovesPlayer() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer(); // (0,0)
        ConveyorBelt belt = new ConveyorBelt();
        belt.setHeading(Heading.EAST);
        Space from = board.getSpace(0, 0);
        from.getActions().add(belt);

        boolean moved = belt.doAction(gameController, from);

        Assertions.assertTrue(moved, "Conveyor belt should report movement.");
        Assertions.assertEquals(current, board.getSpace(1, 0).getPlayer(), "Player should have been carried one space east.");
    }

    @Test
    void conveyorBeltBlockedByWallIsNoOp() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer(); // (0,0)
        ConveyorBelt belt = new ConveyorBelt();
        belt.setHeading(Heading.EAST);
        Space from = board.getSpace(0, 0);
        from.getActions().add(belt);
        from.getWalls().add(Heading.EAST);

        boolean moved = belt.doAction(gameController, from);

        Assertions.assertFalse(moved, "Belt should not move the player when the exit is walled.");
        Assertions.assertEquals(current, from.getPlayer(), "Player should stay put when the belt is blocked.");
    }

    // ---------- A6d/A6e: Checkpoints ----------

    @Test
    void checkpointAwardedInOrder() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        Checkpoint checkpoint = new Checkpoint(1);
        Space space = current.getSpace();
        space.getActions().add(checkpoint);

        checkpoint.doAction(gameController, space);

        Assertions.assertEquals(1, current.getNumOfCheckpoints(), "Player should have collected checkpoint 1.");
    }

    @Test
    void checkpointOutOfOrderDoesNotAward() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        Checkpoint checkpoint = new Checkpoint(2); // player has 0 — can't collect #2 yet
        Space space = current.getSpace();

        checkpoint.doAction(gameController, space);

        Assertions.assertEquals(0, current.getNumOfCheckpoints(), "Out-of-order checkpoint should not be awarded.");
    }

    @Test
    void lastCheckpointEndsGameAndSetsWinner() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        current.setNumOfCheckpoints(1); // pretend we collected #1 earlier

        Checkpoint last = new Checkpoint(2);
        last.setLast(true);
        last.doAction(gameController, current.getSpace());

        Assertions.assertEquals(2, current.getNumOfCheckpoints(), "Final checkpoint should be counted.");
        Assertions.assertEquals(Phase.FINISHED, board.getPhase(), "Game should be in FINISHED phase.");
        Assertions.assertEquals(current, board.getWinner(), "Winning player should be recorded on the board.");
    }

    @Test
    void nonLastCheckpointDoesNotEndGame() {
        Board board = gameController.board;
        Player current = board.getCurrentPlayer();
        Checkpoint first = new Checkpoint(1); // not marked last

        first.doAction(gameController, current.getSpace());

        Assertions.assertNotEquals(Phase.FINISHED, board.getPhase(), "Non-final checkpoint should not end the game.");
        Assertions.assertNull(board.getWinner(), "No winner should be recorded yet.");
    }

    // ---------- A6e: interactive command card ----------

    @Test
    void executeCommandOptionAndContinueAppliesChosenOption() {
        Board board = gameController.board;
        // Arrange: put all players into a well-defined activation state
        board.setPhase(Phase.PROGRAMMING);
        for (int i = 0; i < board.getPlayersNumber(); i++) {
            Player p = board.getPlayer(i);
            p.getProgramField(0).setCard(new CommandCard(Command.OPTION_LEFT_RIGHT));
            for (int r = 1; r < Player.NO_REGISTERS; r++) {
                p.getProgramField(r).setCard(null);
            }
        }
        gameController.finishProgrammingPhase();
        gameController.executeStep(); // triggers interactive card for Player 0

        Player p0 = board.getPlayer(0);
        Heading initial = p0.getHeading();
        Assertions.assertEquals(Phase.PLAYER_INTERACTION, board.getPhase(), "Interactive card should suspend execution.");
        Assertions.assertEquals(p0, board.getCurrentPlayer(), "Current player should be the one facing the choice.");

        gameController.executeCommandOptionAndContinue(Command.LEFT);

        Assertions.assertEquals(initial.prev(), p0.getHeading(), "LEFT option should rotate the player counter-clockwise.");
        Assertions.assertNotEquals(Phase.PLAYER_INTERACTION, board.getPhase(), "Phase should no longer be PLAYER_INTERACTION after choice.");
    }

    // TODO and there should be more tests added for the different assignments eventually

}
