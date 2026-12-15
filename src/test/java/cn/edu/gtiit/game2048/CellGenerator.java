package cn.edu.gtiit.game2048;

import com.pholser.junit.quickcheck.generator.GenerationStatus;
import com.pholser.junit.quickcheck.generator.Generator;
import com.pholser.junit.quickcheck.random.SourceOfRandomness;

/**
 * Sample generator of cells: the empty cell (20% of the time) and tiles from 2 to 2048.
 *
 * <p>TODO (Lab 2): does it generate every valid cell? Improve it if not. You may also add
 * shrinking, by overriding {@code doShrink}.
 */
public class CellGenerator extends Generator<Cell> {

    public CellGenerator() {
        super(Cell.class);
    }

    @Override
    public Cell generate(SourceOfRandomness random, GenerationStatus status) {
        if (random.nextInt(0, 4) == 0) {
            return Cell.EMPTY;
        }
        return new Cell(1 << random.nextInt(1, 11));
    }
}
