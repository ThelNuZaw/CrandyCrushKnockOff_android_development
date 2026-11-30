package edu.sjsu.android.candycrushknockoff;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Level 1 stays at the original target and move count.
 * Later levels raise the target and cut the moves.
 */
public class LevelTest {

    @Test
    public void levelOneKeepsTheOriginalRules() {
        Level level = Level.of(1);

        assertEquals(1, level.number());
        assertEquals(1000, level.targetScore());
        assertEquals(20, level.moves());
        assertTrue(level.hasNext());
    }

    @Test
    public void eachLevelIsHarderThanTheOneBeforeIt() {
        Level first = Level.of(1);
        Level second = first.next();
        Level third = second.next();

        assertEquals(2, second.number());
        assertEquals(1800, second.targetScore());
        assertEquals(16, second.moves());
        assertTrue(second.hasNext());

        assertEquals(3, third.number());
        assertEquals(2700, third.targetScore());
        assertEquals(15, third.moves());
        assertFalse(third.hasNext());

        assertTrue(second.targetScore() > first.targetScore());
        assertTrue(third.targetScore() > second.targetScore());
        assertTrue(second.moves() < first.moves());
        assertTrue(third.moves() < second.moves());

        assertTrue(threesNeeded(second) > threesNeeded(first));
        assertTrue(threesNeeded(third) > threesNeeded(second));

        // Straight lines of three can still clear every level.
        assertTrue(first.moves() * 180 >= first.targetScore());
        assertTrue(second.moves() * 180 >= second.targetScore());
        assertTrue(third.moves() * 180 >= third.targetScore());
    }

    @Test
    public void numbersOutsideTheRunStayOnARealLevel() {
        assertEquals(1, Level.of(0).number());
        assertEquals(1, Level.of(-4).number());
        assertEquals(3, Level.of(4).number());
        assertEquals(3, Level.of(99).number());
    }

    @Test
    public void scoreCountsEachClearedCandyOnce() {
        assertEquals(0, Level.pointsForCleared(0));
        assertEquals(180, Level.pointsForCleared(3));
        assertEquals(240, Level.pointsForCleared(4));
        assertEquals(300, Level.pointsForCleared(5));
        assertEquals(360, Level.pointsForCleared(6));
    }

    @Test
    public void negativePointsAreRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Level.pointsForCleared(-1)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> Level.addScore(100, -1)
        );
    }

    @Test
    public void scoreStopsAtTheIntegerLimit() {
        assertEquals(
                Integer.MAX_VALUE,
                Level.addScore(Integer.MAX_VALUE - 5, 100)
        );
        assertEquals(
                Integer.MAX_VALUE,
                Level.addScore(Integer.MAX_VALUE, 0)
        );
    }

    @Test
    public void reachingTheTargetOnTheLastMoveWins() {
        assertEquals(
                Level.Result.WON,
                Level.result(1000, 0, 1000)
        );
        assertEquals(
                Level.Result.WON,
                Level.result(2700, 0, 2700)
        );
        assertEquals(
                Level.Result.WON,
                Level.result(1500, 4, 1000)
        );
    }

    @Test
    public void runningOutOfMovesBelowTheTargetLoses() {
        assertEquals(
                Level.Result.LOST,
                Level.result(999, 0, 1000)
        );
        assertEquals(
                Level.Result.LOST,
                Level.result(0, 0, 1800)
        );
        assertEquals(
                Level.Result.PLAYING,
                Level.result(999, 1, 1000)
        );
        assertEquals(
                Level.Result.PLAYING,
                Level.result(0, 20, 1000)
        );
    }

    private static int threesNeeded(Level level) {
        return (level.targetScore() + 179) / 180;
    }
}
