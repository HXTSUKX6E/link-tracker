package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubClient {

    private static final String ISSUES_URI =
            "/repos/{owner}/{repo}/issues?state=all&sort=created&direction=desc&per_page=1";
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_MAP_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient githubRestClient;

    public Optional<LinkUpdate> fetchLatestUpdate(String owner, String repo, Instant since) {
        try {
            List<Map<String, Object>> items = githubRestClient
                    .get()
                    .uri(ISSUES_URI, owner, repo)
                    .retrieve()
                    .body(LIST_MAP_TYPE);

            if (items == null || items.isEmpty()) {
                return Optional.empty();
            }
            Map<String, Object> item = items.getFirst();

            String createdAtStr = (String) item.get("created_at");
            Instant createdAt = createdAtStr != null ? Instant.parse(createdAtStr) : Instant.EPOCH;
            if (!createdAt.isAfter(since)) {
                return Optional.empty();
            }

            String title = (String) item.get("title");
            String author = item.get("user") instanceof Map<?, ?> user ? (String) user.get("login") : "";
            String rawBody = (String) item.get("body");

            return Optional.of(LinkUpdate.of(
                    title != null ? title : "", author != null ? author : "", createdAt, rawBody, createdAt));
        } catch (Exception e) {
            log.atWarn()
                    .addKeyValue("owner", owner)
                    .addKeyValue("repo", repo)
                    .setCause(e)
                    .log("Failed to fetch GitHub update");
            return Optional.empty();
        }
    }
}
