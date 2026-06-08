package backend.academy.linktracker.scrapper.resilience;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.properties.BackoffStrategy;
import backend.academy.linktracker.scrapper.properties.RetryConfigProperties;
import io.github.resilience4j.core.IntervalFunction;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/** Verifies that the wait-interval strategy is selected entirely from configuration. */
class BackoffStrategyTest {

    private static RetryConfigProperties props(BackoffStrategy strategy) {
        RetryConfigProperties props = new RetryConfigProperties();
        props.setWaitDuration(Duration.ofMillis(100));
        props.setMultiplier(2.0);
        props.setMaxWaitDuration(Duration.ofSeconds(10));
        props.setBackoffStrategy(strategy);
        return props;
    }

    @Test
    void constantStrategy_keepsIntervalFixed() {
        IntervalFunction fn = props(BackoffStrategy.CONSTANT).toIntervalFunction();

        assertThat(fn.apply(1)).isEqualTo(100L);
        assertThat(fn.apply(2)).isEqualTo(100L);
        assertThat(fn.apply(3)).isEqualTo(100L);
    }

    @Test
    void exponentialStrategy_growsByMultiplier() {
        IntervalFunction fn = props(BackoffStrategy.EXPONENTIAL).toIntervalFunction();

        assertThat(fn.apply(1)).isEqualTo(100L);
        assertThat(fn.apply(2)).isEqualTo(200L);
        assertThat(fn.apply(3)).isEqualTo(400L);
    }

    @Test
    void exponentialStrategy_isCappedAtMaxWaitDuration() {
        RetryConfigProperties props = props(BackoffStrategy.EXPONENTIAL);
        props.setMaxWaitDuration(Duration.ofMillis(250));
        IntervalFunction fn = props.toIntervalFunction();

        assertThat(fn.apply(1)).isEqualTo(100L);
        assertThat(fn.apply(2)).isEqualTo(200L);
        assertThat(fn.apply(3)).isEqualTo(250L);
        assertThat(fn.apply(10)).isEqualTo(250L);
    }

    @Test
    void exponentialRandomStrategy_staysWithinJitterBounds() {
        RetryConfigProperties props = props(BackoffStrategy.EXPONENTIAL_RANDOM);
        props.setRandomizationFactor(0.5);
        IntervalFunction fn = props.toIntervalFunction();

        // attempt 2 nominal interval is 200ms; jitter of 0.5 keeps it within [100ms, 300ms)
        for (int i = 0; i < 50; i++) {
            long interval = fn.apply(2);
            assertThat(interval).isBetween(100L, 300L);
        }
    }
}
