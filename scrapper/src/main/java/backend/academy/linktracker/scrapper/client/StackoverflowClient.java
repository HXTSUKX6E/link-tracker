package backend.academy.linktracker.scrapper.client;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class StackoverflowClient {

    private final RestClient stackoverflowRestClient;

    public Instant fetchLastUpdated(long questionId) {
        Map<?, ?> body = stackoverflowRestClient
                .get()
                .uri("/questions/{id}?site=stackoverflow", questionId)
                .retrieve()
                .body(Map.class);
        if (body == null) {
            return Instant.EPOCH;
        }
        Object itemsObj = body.get("items");
        if (!(itemsObj instanceof List<?> items) || items.isEmpty()) {
            return Instant.EPOCH;
        }
        Object item = items.getFirst();
        if (!(item instanceof Map<?, ?> map)) {
            return Instant.EPOCH;
        }
        Object updated = map.get("last_activity_date");
        if (updated instanceof Number epoch) {
            return Instant.ofEpochSecond(epoch.longValue());
        }
        return Instant.EPOCH;
    }
}
