package backend.academy.linktracker.scrapper.client;

import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class GithubClient {

    private final RestClient githubRestClient;

    public Instant fetchLastUpdated(String owner, String repo) {
        Map<?, ?> body = githubRestClient
                .get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .body(Map.class);
        Object updatedAt = body == null ? null : body.get("updated_at");
        return updatedAt instanceof String value ? Instant.parse(value) : Instant.EPOCH;
    }
}
