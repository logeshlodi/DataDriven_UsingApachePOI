package io.github.logeshlodi.apachepoi.lesson00_cricket_worked_example;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.expectThrows;

import org.testng.annotations.Test;

/**
 * The strike rate rule on its own, with the edge cases a scorer knows. Plain Java, no workbook:
 * a rule is checked fastest where it is written.
 */
public class StrikeRateTest {

    @Test
    public void roundsToOneDecimalLikeTheScorecard() {
        assertEquals(StrikeRate.of(64, 58).toString(), "110.3");   // 110.344... rounds down
        assertEquals(StrikeRate.of(13, 17).toString(), "76.5");    // 76.470... rounds up
        assertEquals(StrikeRate.of(50, 50).toString(), "100.0");
    }

    @Test
    public void noBallFacedIsZeroNotADivisionByZero() {
        assertEquals(StrikeRate.of(0, 0).toString(), "0.0");   // a batter who is in but has not faced yet
    }

    @Test
    public void aDuckIsZero() {
        assertEquals(StrikeRate.of(0, 4).toString(), "0.0");   // out for 0 off 4 balls
    }

    @Test
    public void negativeNumbersAreRefused() {
        IllegalArgumentException error = expectThrows(IllegalArgumentException.class, () -> StrikeRate.of(-1, 10));
        assertEquals(error.getMessage(), "runs and balls cannot be negative, were -1 and 10");
    }
}
