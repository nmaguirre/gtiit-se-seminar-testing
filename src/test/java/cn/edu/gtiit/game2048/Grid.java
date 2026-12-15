package cn.edu.gtiit.game2048;

import java.util.Arrays;
import java.util.Random;

/**
 * An immutable description of a board, for property-based tests: the value of every cell
 * (0 for an empty cell) and the seed of the board's random generator.
 *
 * <p>Generators produce grids rather than boards. A board is mutable, and most properties
 * change their board (by moving, for instance). When a property fails, junit-quickcheck
 * shrinks the input it generated, after the property has run, so that input must not have
 * changed. Each call to {@link #toBoard()} builds a new board, which a property may change
 * freely.
 */
public final class Grid {

    private final int[][] cells;
    private final long seed;

    /**
     * Creates a grid.
     *
     * @param cells the cell values, a non-empty square matrix (copied)
     * @param seed  the seed of the random generator of the boards built from this grid
     */
    public Grid(int[][] cells, long seed) {
        this.cells = copy(cells);
        this.seed = seed;
    }

    /** Returns the number of rows (and columns). */
    public int size() {
        return cells.length;
    }

    /** Returns a copy of the cell values. */
    public int[][] cells() {
        return copy(cells);
    }

    /** Returns the seed of the random generator of the boards built from this grid. */
    public long seed() {
        return seed;
    }

    /**
     * Builds a new board with these cells, score 0 and {@code new Random(seed())} as its random
     * generator.
     */
    public Board toBoard() {
        return Board.of(copy(cells), new Random(seed));
    }

    static int[][] copy(int[][] matrix) {
        int[][] copy = new int[matrix.length][];
        for (int r = 0; r < matrix.length; r++) {
            copy[r] = matrix[r].clone();
        }
        return copy;
    }

    @Override
    public String toString() {
        return Arrays.deepToString(cells) + " (seed " + seed + ")";
    }
}
