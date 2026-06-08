package backend.academy.linktracker.scrapper.properties;

/**
 * Wait-interval strategy between retry attempts.
 *
 * <ul>
 *   <li>{@link #CONSTANT} — fixed delay equal to {@code wait-duration} (default).
 *   <li>{@link #EXPONENTIAL} — {@code wait-duration * multiplier^(attempt-1)}, capped at {@code max-wait-duration}.
 *   <li>{@link #EXPONENTIAL_RANDOM} — exponential backoff with jitter ({@code randomization-factor}) to avoid the
 *       thundering-herd effect.
 * </ul>
 */
public enum BackoffStrategy {
    CONSTANT,
    EXPONENTIAL,
    EXPONENTIAL_RANDOM
}
