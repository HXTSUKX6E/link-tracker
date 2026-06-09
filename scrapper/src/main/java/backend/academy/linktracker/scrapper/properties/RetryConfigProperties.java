package backend.academy.linktracker.scrapper.properties;

import io.github.resilience4j.core.IntervalFunction;
import java.time.Duration;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.retry")
public class RetryConfigProperties {

    private int maxAttempts = 3;
    private Duration waitDuration = Duration.ofMillis(500);
    private List<Integer> retryableStatuses = List.of(500, 502, 503, 504);

    /** Strategy used to compute the wait interval between attempts. */
    private BackoffStrategy backoffStrategy = BackoffStrategy.CONSTANT;

    /** Growth factor for the exponential strategies (interval is multiplied by this value after each attempt). */
    private double multiplier = 2.0;

    /** Upper bound for the wait interval, preventing unbounded growth with exponential backoff. */
    private Duration maxWaitDuration = Duration.ofSeconds(10);

    /** Jitter factor (0..1) applied by {@link BackoffStrategy#EXPONENTIAL_RANDOM}. */
    private double randomizationFactor = 0.5;

    /**
     * Builds the resilience4j {@link IntervalFunction} matching the configured {@link #backoffStrategy}. The chosen
     * strategy is fully driven by configuration, so switching from constant to exponential backoff requires no code
     * changes.
     */
    public IntervalFunction toIntervalFunction() {
        return switch (backoffStrategy) {
            case CONSTANT -> IntervalFunction.of(waitDuration);
            case EXPONENTIAL -> IntervalFunction.ofExponentialBackoff(waitDuration, multiplier, maxWaitDuration);
            case EXPONENTIAL_RANDOM ->
                IntervalFunction.ofExponentialRandomBackoff(
                        waitDuration, multiplier, randomizationFactor, maxWaitDuration);
        };
    }
}
