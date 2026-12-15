package cn.edu.gtiit.game2048;

import cn.edu.gtiit.game2048.Board.Direction;
import com.pholser.junit.quickcheck.From;
import com.pholser.junit.quickcheck.Property;
import com.pholser.junit.quickcheck.runner.JUnitQuickcheck;
import org.junit.runner.RunWith;

import static cn.edu.gtiit.game2048.Boards.sum;
import static cn.edu.gtiit.game2048.Boards.values;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Sample properties of {@link Board}. Add your own properties here (Lab 2).
 *
 * <p>Properties receive a {@link Grid}, not a board, and build a new board from it with
 * {@link Grid#toBoard()}. A property may then change its board freely: the generated grid
 * stays as it was, which junit-quickcheck needs in order to shrink it.
 */
@RunWith(JUnitQuickcheck.class)
public class BoardProperties {

    /** Enums such as {@link Direction} need no generator: junit-quickcheck picks a constant. */
    @Property
    public void movesKeepTheSumOfTheTiles(@From(GridGenerator.class) Grid grid, Direction direction) {
        Board board = grid.toBoard();
        board.move(direction);
        assertEquals(sum(grid.cells()), sum(values(board)));
        assertTrue(board.repOK());
    }

    // TODO (Lab 2): add your own properties of Board.
}
