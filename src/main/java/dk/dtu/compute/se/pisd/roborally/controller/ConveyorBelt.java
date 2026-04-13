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

import dk.dtu.compute.se.pisd.roborally.model.Heading;
import dk.dtu.compute.se.pisd.roborally.model.Player;
import dk.dtu.compute.se.pisd.roborally.model.Space;
import org.jetbrains.annotations.NotNull;

/**
 * This class represents a conveyor belt on a space.
 *
 * @author Ekkart Kindler, ekki@dtu.dk
 *
 */
// XXX A6b this class might give you some inspiration for
//         implementing the class CheckPoint
// XXX A6d remember to also implement the doAction method for the
//         class CheckPoint you added in Assignment 6b
public class ConveyorBelt extends FieldAction {

    private Heading heading;

    public Heading getHeading() {
        return heading;
    }

    public void setHeading(Heading heading) {
        this.heading = heading;
    }

    /**
     * Carries a robot on {@code space} one step in the belt's heading. If the
     * target is blocked by a wall or the board edge the action is skipped. If
     * another robot is standing on the target space, it is pushed further
     * along the belt's heading (recursively); if that push is blocked the
     * belt does not fire.
     *
     * @return {@code true} if a robot was moved, {@code false} otherwise
     */
    @Override
    public boolean doAction(@NotNull GameController gameController, @NotNull Space space) {
        // TODO DONE A6d: needs to be implemented
        // ...

        Player player = space.getPlayer();
        if (player == null) {
            return false;
        }
        Space target = space.board.getNeighbour(space, this.heading);
        if (target == null) {
            // belt blocked by wall or board edge — nothing happens
            return false;
        }
        if (target.getPlayer() != null) {
            // push the blocking robot one step further along the belt's heading
            if (!gameController.pushRobot(target.getPlayer(), this.heading)) {
                return false;
            }
        }
        player.setSpace(target);
        return true;
    }

}
