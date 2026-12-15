package cn.edu.gtiit.game2048;

import java.util.Objects;

import randoop.CheckRep;

/**
 * A single cell of the 2048 board.
 *
 * <p>A cell is either empty (value 0) or holds a tile whose value is a power of two
 * greater than or equal to 2 (2, 4, 8, 16, ...). The largest possible value is
 * {@link #MAX_VALUE}, the largest power of two that fits in an {@code int}.
 *
 * <p>Representation invariant: {@code value == 0}, or {@code value >= 2} and
 * {@code value} is a power of two.
 *
 * <p>Cells are immutable: once created, a cell never changes its value.
 */
public final class Cell {

    /**
     * The empty cell (value 0).
     */
    public static final Cell EMPTY = new Cell(0);

    /**
     * The largest value a cell can hold: 2<sup>30</sup>, the largest power of two that fits
     * in an {@code int}.
     */
    public static final int MAX_VALUE = 1 << 30;

    /**
     * The value of the cell: 0 for an empty cell, otherwise a power of two &gt;= 2.
     */
    private final int value;

    /**
     * Creates a cell with the given value.
     *
     * @param value 0 for an empty cell, or a power of two greater than or equal to 2
     * @throws IllegalArgumentException if {@code value} is negative, or if it is positive
     *                                  but not a power of two greater than or equal to 2
     */
    public Cell(int value) {
        // Negative values have more than one bit set, so the bit count rejects them too
        if (value != 0 && (value == 1 || Integer.bitCount(value) != 1)) {
            throw new IllegalArgumentException("Cell value must be 0 or a power of two >= 2: " + value);
        }
        this.value = value;
    }

    /**
     * Checks whether this cell is empty.
     *
     * @return {@code true} if and only if the value of this cell is 0
     */
    public boolean isEmpty() {
        return value == 0;
    }

    /**
     * Returns the value of this cell.
     *
     * @return the value of this cell (0 for an empty cell)
     */
    public int getValue() {
        return value;
    }

    /**
     * Checks whether this cell can merge with another cell.
     * Two cells can merge if and only if both are non-empty and they have the same value.
     *
     * @param other the other cell
     * @return {@code true} if this cell and {@code other} can merge
     * @throws NullPointerException if {@code other} is {@code null}
     */
    public boolean canMergeWith(Cell other) {
        if(other == null) throw new NullPointerException();
        return other.value == this.value && this.value != 0;
    }

    /**
     * Merges this cell with another one. Neither cell changes: the result is a new cell
     * whose value is twice the value of this cell.
     *
     * @param other the cell to merge with
     * @return a new cell with twice the value of this cell
     * @throws NullPointerException     if {@code other} is {@code null}
     * @throws IllegalArgumentException if the cells cannot merge (see {@link #canMergeWith(Cell)}),
     *                                  or if the merged value would be greater than
     *                                  {@link #MAX_VALUE}
     */
    public Cell mergeWith(Cell other) {
        if(other == null) throw new NullPointerException();
        if(!this.canMergeWith(other)) throw new IllegalArgumentException();
        return new Cell(this.value * 2);
    }

    /**
     * Checks the representation invariant of this cell (see the class documentation).
     * Randoop calls this method on every cell it creates, because of {@link CheckRep}.
     *
     * @return {@code true} if and only if the representation invariant holds
     */
    @CheckRep
    public boolean repOK() {
        // TODO (Lab 2): check the representation invariant stated in the class documentation.
        return true;
    }

    /**
     * Two cells are equal if and only if they have the same value.
     *
     * @param o the object to compare with
     * @return {@code true} if {@code o} is a cell with the same value as this cell
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Cell other = (Cell) o;
        return value == other.value;
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code of this cell
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(value);
    }

    /**
     * Returns {@code "."} for an empty cell, and the value of the cell otherwise.
     *
     * @return a string representation of this cell
     */
    @Override
    public String toString() {
        return isEmpty() ? "." : String.valueOf(value);
    }

    @Override
    public Cell clone() {
        return new Cell(value);
    }
}
