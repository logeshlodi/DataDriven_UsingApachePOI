package io.github.logeshlodi.apachepoi.lesson00_cricket_worked_example;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A batter's strike rate: runs for every 100 balls faced, to one decimal place.
 *
 * <p>Rohan Iyer has 64 runs off 58 balls, so the strike rate is 64 x 100 / 58 = 110.3.
 * The scorecard workbook works this out with an Excel formula; this class works it out in Java,
 * so the test can check the formula against a second, independent answer.
 */
public final class StrikeRate {

    private StrikeRate() {
        // Only a static method: no instances.
    }

    /**
     * Works out the strike rate.
     *
     * @return the strike rate rounded half up to one decimal, or 0.0 for a batter who has faced no ball yet
     * @throws IllegalArgumentException if runs or balls are negative
     */
    public static BigDecimal of(int runs, int balls) {
        if (runs < 0 || balls < 0) {
            throw new IllegalArgumentException("runs and balls cannot be negative, were " + runs + " and " + balls);
        }
        if (balls == 0) {
            return BigDecimal.ZERO.setScale(1);   // not out 0 off 0: no division by zero
        }
        // BigDecimal, not double: 64 * 100 / 58 is 110.344..., and it must round the way a scorer does.
        return BigDecimal.valueOf(runs * 100L).divide(BigDecimal.valueOf(balls), 1, RoundingMode.HALF_UP);
    }
}
