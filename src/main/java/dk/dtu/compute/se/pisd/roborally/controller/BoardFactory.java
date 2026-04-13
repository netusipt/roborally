package dk.dtu.compute.se.pisd.roborally.controller;

import dk.dtu.compute.se.pisd.roborally.model.Board;
import dk.dtu.compute.se.pisd.roborally.model.Heading;
import dk.dtu.compute.se.pisd.roborally.model.Space;

import java.util.ArrayList;
import java.util.List;

/**
 * A factory for creating boards. The factory itself is implemented as a singleton.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 */
// XXX A3: might be used for creating a first slightly more interesting board.
public class BoardFactory {

    /**
     * The single instance of this class, which is lazily instantiated on demand.
     */
    static private BoardFactory instance = null;


    private List<String> boardNames;

    /**
     * Constructor for BoardFactory. It is private in order to make the factory a singleton.
     */
    private BoardFactory() {
        this.boardNames = new ArrayList<>();

        this.boardNames.add("default");
        this.boardNames.add("whirlpool");
        this.boardNames.add("hard");
    }

    /**
     * Returns the single instance of this factory. The instance is lazily
     * instantiated when requested for the first time.
     *
     * @return the single instance of the BoardFactory
     */
    public static BoardFactory getInstance() {
        if (instance == null) {
            instance = new BoardFactory();
        }
        return instance;
    }

    /**
     * Creates a new board of given name of a board, which indicates
     * which type of board should be created. If the name is null or
     * unknown, the default board is returned.
     *
     * @param name the given name of the board
     * @return the new board corresponding to that name
     */
    public Board createBoard(String name) {
        // TODO DONE A6b: Implement this method properly as described in Assignment 6b.
        //     Dependent on the provided name, create a board accordingly and
        //     return it. In case the name is null, some default board should
        //     be returned (defensive programming).

        if (name == null || !boardNames.contains(name)) {
            name = "default";
        }
        Board board = new Board(8, 8, name);

        switch (name) {
            case "default" -> buildDefaultBoard(board);
            case "whirlpool" -> buildWhirlpoolBoard(board);
            case "hard" -> buildHardBoard(board);
        }

        return board;
    }

    /**
     * Introductory board. Three checkpoints on a clockwise route around
     * the perimeter, a southbound conveyor belt helps on the right side,
     * and two walls create a small obstacle in the middle.
     */
    private void buildDefaultBoard(Board board) {
        // Obstacle walls near the centre
        wall(board, 3, 3, Heading.NORTH);
        wall(board, 4, 3, Heading.NORTH);
        wall(board, 3, 3, Heading.WEST);

        // Helper belt chain going SOUTH along column 6 (y = 2..5)
        belt(board, 6, 2, Heading.SOUTH);
        belt(board, 6, 3, Heading.SOUTH);
        belt(board, 6, 4, Heading.SOUTH);
        belt(board, 6, 5, Heading.SOUTH);

        // Short belt going WEST on the bottom row
        belt(board, 4, 7, Heading.WEST);
        belt(board, 3, 7, Heading.WEST);

        // Checkpoints (clockwise)
        checkpoint(board, 7, 2, 1, false);
        checkpoint(board, 7, 6, 2, false);
        checkpoint(board, 0, 7, 3, true);
    }

    /**
     * A more challenging board built around a 2x2 clockwise conveyor belt
     * whirlpool in the middle. Enter it at your own risk — you can get
     * carried for a whole rotation. Four checkpoints in the corners.
     */
    private void buildWhirlpoolBoard(Board board) {
        // 2x2 clockwise whirlpool around spaces (3,3), (4,3), (4,4), (3,4)
        belt(board, 3, 3, Heading.EAST);
        belt(board, 4, 3, Heading.SOUTH);
        belt(board, 4, 4, Heading.WEST);
        belt(board, 3, 4, Heading.NORTH);

        // Walls making the whirlpool partially "sticky" — belts on the edge
        // have a wall on the far side so you cannot be ejected outward
        wall(board, 3, 3, Heading.NORTH);
        wall(board, 4, 4, Heading.SOUTH);

        // A couple of entry belts that feed the whirlpool
        belt(board, 2, 3, Heading.EAST);
        belt(board, 5, 4, Heading.WEST);

        // Scattered obstacles
        wall(board, 1, 6, Heading.SOUTH);
        wall(board, 6, 1, Heading.NORTH);
        wall(board, 2, 0, Heading.EAST);

        // Checkpoints in three corners
        checkpoint(board, 7, 0, 1, false);
        checkpoint(board, 7, 7, 2, false);
        checkpoint(board, 0, 7, 3, false);
        checkpoint(board, 0, 4, 4, true);
    }

    /**
     * A dense, maze-like board. Corridors formed by walls force careful
     * routing, and a fast eastbound belt shortcuts across the top.
     */
    private void buildHardBoard(Board board) {
        // Eastbound express belt along row 0 (skipping spawn at (0,0))
        belt(board, 1, 0, Heading.EAST);
        belt(board, 2, 0, Heading.EAST);
        belt(board, 3, 0, Heading.EAST);
        belt(board, 4, 0, Heading.EAST);
        belt(board, 5, 0, Heading.EAST);
        belt(board, 6, 0, Heading.EAST);

        // Southbound belt on column 7 (after the express)
        belt(board, 7, 1, Heading.SOUTH);
        belt(board, 7, 2, Heading.SOUTH);

        // Wall corridor segmenting the middle
        wall(board, 2, 4, Heading.NORTH);
        wall(board, 3, 4, Heading.NORTH);
        wall(board, 4, 4, Heading.NORTH);
        wall(board, 5, 4, Heading.NORTH);
        // Gap at x = 6 lets players pass through row 3/4

        // Lower half walls
        wall(board, 2, 6, Heading.EAST);
        wall(board, 5, 6, Heading.WEST);
        wall(board, 4, 6, Heading.SOUTH);

        // Short belt pair pushing WEST on bottom row
        belt(board, 6, 7, Heading.WEST);
        belt(board, 5, 7, Heading.WEST);

        // Four checkpoints forming a figure-eight route
        checkpoint(board, 7, 3, 1, false);
        checkpoint(board, 1, 5, 2, false);
        checkpoint(board, 6, 6, 3, false);
        checkpoint(board, 0, 7, 4, true);
    }

    private void wall(Board board, int x, int y, Heading heading) {
        Space space = board.getSpace(x, y);
        if (space != null) {
            space.getWalls().add(heading);
        }
    }

    private void belt(Board board, int x, int y, Heading heading) {
        Space space = board.getSpace(x, y);
        if (space == null) return;
        ConveyorBelt belt = new ConveyorBelt();
        belt.setHeading(heading);
        space.getActions().add(belt);
    }

    private void checkpoint(Board board, int x, int y, int number, boolean last) {
        Space space = board.getSpace(x, y);
        if (space == null) return;
        Checkpoint cp = new Checkpoint(number);
        cp.setLast(last);
        space.getActions().add(cp);
    }

    // TODO DONE A6b: add a method that returns a list (of type List<String>)
    //     of all available board names. The corresponding method
    //     createBoard(String name) must return a board for any of the
    //     names in this list. Make sure that the new method that you create
    //     here has a proper JavaDoc documentation.
    //

    /**
     * Returns the names of all available boards. Each name in the returned
     * list can be passed to {@link #createBoard(String)} to produce a Board.
     *
     * @return the names of all available boards
     */
    public List<String> getBoardNames() {
        return this.boardNames;
    }


}
