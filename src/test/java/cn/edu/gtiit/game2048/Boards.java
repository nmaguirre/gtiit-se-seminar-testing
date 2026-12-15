package cn.edu.gtiit.game2048;

/**
 * Helper functions on boards, for tests and properties. Add your own helpers here.
 */
final class Boards {

    private Boards() {
    }

    /** The values of all cells of a board, row by row (0 for an empty cell). */
    static int[][] values(Board board) {
        int n = board.getSize();
        int[][] values = new int[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                values[r][c] = board.getCell(r, c).getValue();
            }
        }
        return values;
    }

    /** The sum of all values. */
    static long sum(int[][] values) {
        long sum = 0;
        for (int[] row : values) {
            for (int v : row) {
                sum += v;
            }
        }
        return sum;
    }
}
