package edu.sjsu.android.candycrushknockoff;

import java.util.Random;

/**
 * Finds and clears lines of three or more identical candies.
 * The board is a rectangle of candy ids. An empty cell is not a candy.
 */
public class CandyMatch {

    /** No candy in this cell. Empty cells never count as a match. */
    public static final int EMPTY = -1;

    private CandyMatch() {
    }

    /**
     * Detects horizontal and vertical matches of three or more
     * identical candies.
     */
    public static boolean[][] findMatches(int[][] board) {
        int rows = board.length;
        int cols = board[0].length;
        boolean[][] matched = new boolean[rows][cols];

        markHorizontal(board, matched, rows, cols);
        markVertical(board, matched, rows, cols);

        return matched;
    }

    /**
     * Removes candies after a valid match.
     * Returns how many candies were cleared. A board with no match
     * is left as it is.
     */
    public static int removeMatches(int[][] board) {
        boolean[][] matched = findMatches(board);
        int removed = 0;

        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                if (matched[row][col]) {
                    board[row][col] = EMPTY;
                    removed++;
                }
            }
        }

        return removed;
    }

    /**
     * Moves candies down to fill the empty spaces after a match.
     * The candies keep their order. Empty cells stay on top.
     * Returns how many candies moved.
     */
    public static int dropCandies(int[][] board) {
        int rows = board.length;
        int cols = board[0].length;
        int moved = 0;

        for (int col = 0; col < cols; col++) {
            int write = rows - 1;

            for (int row = rows - 1; row >= 0; row--) {
                int candy = board[row][col];

                if (candy == EMPTY) {
                    continue;
                }

                if (write != row) {
                    board[write][col] = candy;
                    board[row][col] = EMPTY;
                    moved++;
                }

                write--;
            }
        }

        return moved;
    }

    /**
     * Removes a match, then lets the candies above fall.
     * Repeats when the fall makes another match.
     * Returns how many candies were cleared.
     */
    public static int removeAndDrop(int[][] board) {
        int removed = 0;
        int cleared;

        do {
            cleared = removeMatches(board);
            removed += cleared;

            if (cleared > 0) {
                dropCandies(board);
            }
        } while (cleared > 0);

        return removed;
    }

    /**
     * Generates new candies in the empty cells at the top.
     * Candies already on the board stay where they are.
     * A new candy is picked so it does not finish a line of three
     * when another candy can be placed there instead.
     * Returns how many candies were added.
     */
    public static int generateNewCandies(
            int[][] board,
            Random random,
            int kinds
    ) {
        int rows = board.length;
        int cols = board[0].length;
        int added = 0;

        for (int col = 0; col < cols; col++) {
            for (int row = 0; row < rows; row++) {
                if (board[row][col] != EMPTY) {
                    break;
                }

                board[row][col] = pickCandy(
                        board,
                        row,
                        col,
                        random,
                        kinds
                );
                added++;
            }
        }

        return added;
    }

    /**
     * Removes a match, lets the candies fall, then refills the top.
     * Repeats when the new candies make another match.
     * Returns how many candies were cleared.
     */
    public static int removeDropAndRefill(
            int[][] board,
            Random random,
            int kinds
    ) {
        int removed = 0;
        int limit = board.length * board[0].length;

        for (int pass = 0; pass < limit; pass++) {
            removed += removeAndDrop(board);

            if (!hasEmpty(board)) {
                break;
            }

            generateNewCandies(board, random, kinds);

            if (!hasMatch(board)) {
                break;
            }
        }

        return removed;
    }

    /**
     * Picks a candy that does not complete a line.
     * If every candy would make a line, the last one is still placed
     * so the cell does not stay empty.
     */
    private static int pickCandy(
            int[][] board,
            int row,
            int col,
            Random random,
            int kinds
    ) {
        int first = random.nextInt(kinds);
        int chosen = first;

        for (int attempt = 0; attempt < kinds; attempt++) {
            chosen = (first + attempt) % kinds;

            if (!completesLine(board, row, col, chosen)) {
                return chosen;
            }
        }

        return chosen;
    }

    private static boolean completesLine(
            int[][] board,
            int row,
            int col,
            int candy
    ) {
        int rows = board.length;
        int cols = board[0].length;
        int across = 1;

        for (int next = col - 1;
                next >= 0 && board[row][next] == candy;
                next--) {
            across++;
        }

        for (int next = col + 1;
                next < cols && board[row][next] == candy;
                next++) {
            across++;
        }

        if (across >= 3) {
            return true;
        }

        int vertical = 1;

        for (int next = row - 1;
                next >= 0 && board[next][col] == candy;
                next--) {
            vertical++;
        }

        for (int next = row + 1;
                next < rows && board[next][col] == candy;
                next++) {
            vertical++;
        }

        return vertical >= 3;
    }

    private static boolean hasEmpty(int[][] board) {
        for (int[] row : board) {
            for (int candy : row) {
                if (candy == EMPTY) {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean hasMatch(int[][] board) {
        boolean[][] matched = findMatches(board);

        for (boolean[] row : matched) {
            for (boolean cell : row) {
                if (cell) {
                    return true;
                }
            }
        }

        return false;
    }

    private static void markHorizontal(
            int[][] board,
            boolean[][] matched,
            int rows,
            int cols
    ) {
        for (int row = 0; row < rows; row++) {
            int col = 0;

            while (col < cols) {
                int candy = board[row][col];
                int end = col + 1;

                while (end < cols && board[row][end] == candy) {
                    end++;
                }

                if (candy != EMPTY && end - col >= 3) {
                    for (int mark = col; mark < end; mark++) {
                        matched[row][mark] = true;
                    }
                }

                col = end;
            }
        }
    }

    private static void markVertical(
            int[][] board,
            boolean[][] matched,
            int rows,
            int cols
    ) {
        for (int col = 0; col < cols; col++) {
            int row = 0;

            while (row < rows) {
                int candy = board[row][col];
                int end = row + 1;

                while (end < rows && board[end][col] == candy) {
                    end++;
                }

                if (candy != EMPTY && end - row >= 3) {
                    for (int mark = row; mark < end; mark++) {
                        matched[mark][col] = true;
                    }
                }

                row = end;
            }
        }
    }

    /**
     * True when an adjacent swap would make a line of three.
     * Candies that are already matching do not count as a swap.
     */
    public static boolean hasMove(int[][] board) {
        int rows = board.length;
        int cols = board[0].length;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (col + 1 < cols
                        && swapMakesMatch(board, row, col, row, col + 1)) {
                    return true;
                }

                if (row + 1 < rows
                        && swapMakesMatch(board, row, col, row + 1, col)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Fills every cell. The board starts with no line of three
     * and at least one swap that makes a match.
     */
    public static void deal(int[][] board, Random random, int kinds) {
        fillAvoidingLines(board, random, kinds);

        if (!hasMove(board)) {
            reshuffleUntilPlayable(board, random, kinds);
        }
    }

    /**
     * Shuffles the candies already on the board until a player
     * can swap, without leaving a line that would clear by itself.
     */
    public static void reshuffleUntilPlayable(
            int[][] board,
            Random random,
            int kinds
    ) {
        int rows = board.length;
        int cols = board[0].length;
        int[] candies = new int[rows * cols];
        int index = 0;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int candy = board[row][col];
                candies[index++] = candy == EMPTY
                        ? random.nextInt(kinds)
                        : candy;
            }
        }

        for (int attempt = 0; attempt < 100; attempt++) {
            shuffle(candies, random);
            writeFlat(board, candies);

            if (!hasMatch(board) && hasMove(board)) {
                return;
            }
        }

        fillAvoidingLines(board, random, kinds);

        if (!hasMatch(board) && hasMove(board)) {
            return;
        }

        plantMove(board, random, kinds);
    }

    private static boolean swapMakesMatch(
            int[][] board,
            int row,
            int col,
            int otherRow,
            int otherCol
    ) {
        int first = board[row][col];
        int second = board[otherRow][otherCol];

        if (first == second) {
            return false;
        }

        board[row][col] = second;
        board[otherRow][otherCol] = first;

        boolean matched = hasMatch(board);

        board[row][col] = first;
        board[otherRow][otherCol] = second;

        return matched;
    }

    private static void fillAvoidingLines(
            int[][] board,
            Random random,
            int kinds
    ) {
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                board[row][col] = EMPTY;
            }
        }

        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                board[row][col] = pickCandy(
                        board,
                        row,
                        col,
                        random,
                        kinds
                );
            }
        }
    }

    private static void shuffle(int[] candies, Random random) {
        for (int i = candies.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int held = candies[i];
            candies[i] = candies[j];
            candies[j] = held;
        }
    }

    private static void writeFlat(int[][] board, int[] candies) {
        int cols = board[0].length;

        for (int i = 0; i < candies.length; i++) {
            board[i / cols][i % cols] = candies[i];
        }
    }

    /**
     * Plants one swap in the corner when shuffling never finds a move.
     * The rest of the board is filled so it does not start as a match.
     */
    private static void plantMove(
            int[][] board,
            Random random,
            int kinds
    ) {
        int rows = board.length;
        int cols = board[0].length;

        if (rows < 2 || cols < 3 || kinds < 2) {
            fillAvoidingLines(board, random, kinds);
            return;
        }

        int other = 1;

        board[0][0] = 0;
        board[0][1] = 0;
        board[0][2] = other;
        board[1][0] = other;
        board[1][1] = Math.min(2, kinds - 1);
        board[1][2] = 0;

        if (board[1][1] == 0) {
            board[1][1] = other;
        }

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (row < 2 && col < 3) {
                    continue;
                }

                board[row][col] = EMPTY;
            }
        }

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (row < 2 && col < 3) {
                    continue;
                }

                board[row][col] = pickCandy(
                        board,
                        row,
                        col,
                        random,
                        kinds
                );
            }
        }
    }
}
