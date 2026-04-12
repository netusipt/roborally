package dk.dtu.compute.se.pisd.roborally.controller;

/**
 * Thrown when a chain of robots cannot be pushed because the
 * last robot in the chain is blocked by a wall or the board edge.
 */
public class ImpossibleMoveException extends Exception {
}
