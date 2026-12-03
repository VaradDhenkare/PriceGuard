package com.priceguard.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utility class with static helper methods for price calculations.
 *
 * Static utility classes keep business logic DRY and testable.
 * All methods are pure functions — no side effects.
 */
public final class PriceUtils {

    private PriceUtils() {
        // Prevent instantiation — utility class
    }

    /**
     * Calculates the percentage difference between two prices.
     *
     * @return positive = price increased, negative = price dropped
     */
    public static BigDecimal calculatePercentageChange(BigDecimal oldPrice, BigDecimal newPrice) {
        if (oldPrice == null || oldPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return newPrice.subtract(oldPrice)
                .divide(oldPrice, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Checks if the current price meets or is below the desired price.
     */
    public static boolean isPriceBelowTarget(BigDecimal currentPrice, BigDecimal desiredPrice) {
        if (currentPrice == null || desiredPrice == null) return false;
        return currentPrice.compareTo(desiredPrice) <= 0;
    }

    /**
     * Formats a BigDecimal price to a human-readable currency string.
     */
    public static String formatPrice(BigDecimal price) {
        if (price == null) return "N/A";
        return "₹" + price.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
