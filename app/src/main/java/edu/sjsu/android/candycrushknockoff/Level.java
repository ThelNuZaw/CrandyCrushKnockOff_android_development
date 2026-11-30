package edu.sjsu.android.candycrushknockoff;

/**
 * The three boards in a run. Level 1 keeps the original rules.
 * Each later level asks for a higher score in fewer moves.
 */
public final class Level {

    public static final int COUNT = 3;

    /** Points for one cleared candy. A line of three is 180. */
    public static final int POINTS_PER_CANDY = 60;

    public enum Result {
        PLAYING,
        WON,
        LOST
    }

    private final int number;
    private final int targetScore;
    private final int moves;

    private Level(int number, int targetScore, int moves) {
        this.number = number;
        this.targetScore = targetScore;
        this.moves = moves;
    }

    /**
     * Levels outside 1 through 3 stay on the nearest real level.
     */
    public static Level of(int number) {
        if (number >= 3) {
            return new Level(3, 2700, 15);
        }

        if (number == 2) {
            return new Level(2, 1800, 16);
        }

        return new Level(1, 1000, 20);
    }

    public int number() {
        return number;
    }

    public int targetScore() {
        return targetScore;
    }

    public int moves() {
        return moves;
    }

    public boolean hasNext() {
        return number < COUNT;
    }

    public Level next() {
        return of(number + 1);
    }

    /**
     * Reaching the target wins, including on the last move.
     * Running out of moves below the target loses.
     */
    public static Result result(int score, int movesLeft, int target) {
        if (score >= target) {
            return Result.WON;
        }

        if (movesLeft <= 0) {
            return Result.LOST;
        }

        return Result.PLAYING;
    }

    public static int pointsForCleared(int removed) {
        if (removed < 0) {
            throw new IllegalArgumentException(
                    "Points must not be negative"
            );
        }

        return (int) Math.min(
                Integer.MAX_VALUE,
                (long) removed * POINTS_PER_CANDY
        );
    }

    public static int addScore(int score, int pointsEarned) {
        if (pointsEarned < 0) {
            throw new IllegalArgumentException(
                    "Points must not be negative"
            );
        }

        return (int) Math.min(
                Integer.MAX_VALUE,
                (long) score + pointsEarned
        );
    }
}
