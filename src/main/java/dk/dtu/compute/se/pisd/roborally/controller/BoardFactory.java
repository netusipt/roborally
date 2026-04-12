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
     * which type of board should be created. For now the name is ignored.
     *
     * @param name the given name board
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
            case "default":
                // add some walls, actions and checkpoints to some spaces
                Space space = board.getSpace(2,0);
                space.getWalls().add(Heading.SOUTH);
                ConveyorBelt action  = new ConveyorBelt();
                action.setHeading(Heading.EAST);
                space.getActions().add(action);

                space = board.getSpace(1,0);
                space.getWalls().add(Heading.NORTH);
                action = new ConveyorBelt();
                action.setHeading(Heading.EAST);
                space.getActions().add(action);

                space = board.getSpace(1,2);
                space.getWalls().add(Heading.WEST);
                action  = new ConveyorBelt();
                action.setHeading(Heading.SOUTH);
                space.getActions().add(action);

                space = board.getSpace(3,3);
                space.getWalls().add(Heading.EAST);


                Checkpoint newAction;
                space = board.getSpace(5,5);
                newAction = new Checkpoint(1);
                space.getActions().add(newAction);

                Checkpoint checkpoint2;
                space = board.getSpace(2,5);
                checkpoint2 = new Checkpoint(2);
                checkpoint2.setLast(true);
                space.getActions().add(checkpoint2);
                break;
            case "hard":
                space = board.getSpace(5,5);
                space.getWalls().add(Heading.SOUTH);
                action  = new ConveyorBelt();
                action.setHeading(Heading.WEST);
                space.getActions().add(action);

                space = board.getSpace(6,5);
                action  = new ConveyorBelt();
                action.setHeading(Heading.WEST);
                space.getActions().add(action);

                space = board.getSpace(7,0);
                space.getActions().add(new Checkpoint(1));

                space = board.getSpace(0,7);
                Checkpoint hardLast = new Checkpoint(2);
                hardLast.setLast(true);
                space.getActions().add(hardLast);
                break;
        }





        return board;
    }

    // TODO DONE A6b: add a method that returns a list (of type List<String>)
    //     of all available board names. The corresponding method
    //     createBoard(String name) must return a board for any of the
    //     names in this list. Make sure that the new method that you create
    //     here has a proper JavaDoc documentation.
    //

    /**
     *
     * @return names of boards
     */
    public List<String> getBoardNames() {
        return this.boardNames;
    }


}
