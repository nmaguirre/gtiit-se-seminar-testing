package cn.edu.gtiit.game2048;

import com.pholser.junit.quickcheck.generator.GenerationStatus;
import com.pholser.junit.quickcheck.generator.Generator;
import com.pholser.junit.quickcheck.random.SourceOfRandomness;

/**
 * Sample generator of grids (board descriptions, see {@link Grid}): 4 x 4 grids whose cells
 * are chosen uniformly among 0 (empty), 2, 4, 8 and 16.
 *
 * <p>TODO (Lab 2): measure what this generator produces, and improve it. Which boards can it
 * never produce? Which interesting situations does it produce only rarely? You may also add
 * shrinking, by overriding {@code doShrink}.
 */
public class GridGenerator extends Generator<Grid> {

    private static final int[] VALUES = {0, 2, 4, 8, 16};

    public GridGenerator() {
        super(Grid.class);
    }

    @Override
    public Grid generate(SourceOfRandomness random, GenerationStatus status) {
        int size = 4;
        int[][] cells = new int[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                cells[r][c] = VALUES[random.nextInt(0, VALUES.length - 1)];
            }
        }
        return new Grid(cells, random.nextLong());
    }
}
