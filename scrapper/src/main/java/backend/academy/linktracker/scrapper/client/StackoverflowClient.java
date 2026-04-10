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
public class StackoverflowClient {

    private static final String ANSWERS_URI =
            "/questions/{id}/answers?site=stackoverflow&sort=creation&order=desc&pagesize=1&filter=withbody&fromdate={fromdate}";
    private static final String QUESTION_URI = "/questions/{id}?site=stackoverflow";
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient stackoverflowRestClient;

    public Optional<LinkUpdate> fetchLatestAnswer(long questionId, Instant since) {
        try {
            Map<String, Object> answerResponse = stackoverflowRestClient
                    .get()
                    .uri(ANSWERS_URI, questionId, since.getEpochSecond())
                    .retrieve()
                    .body(MAP_TYPE);

            if (answerResponse == null) {
                return Optional.empty();
            }
            Object itemsObj = answerResponse.get("items");
            if (!(itemsObj instanceof List<?> items) || items.isEmpty()) {
                return Optional.empty();
            }
            if (!(items.getFirst() instanceof Map<?, ?> answer)) {
                return Optional.empty();
            }

            Object creationObj = answer.get("creation_date");
            Instant createdAt = creationObj instanceof Number n ? Instant.ofEpochSecond(n.longValue()) : Instant.now();
            if (!createdAt.isAfter(since)) {
                return Optional.empty();
            }

            return Optional.of(buildUpdate(questionId, answer, createdAt));
        } catch (Exception e) {
            log.atWarn().addKeyValue("questionId", questionId).setCause(e).log("Failed to fetch StackOverflow answer");
            return Optional.empty();
        }
    }

    private LinkUpdate buildUpdate(long questionId, Map<?, ?> answer, Instant createdAt) {
        String author = answer.get("owner") instanceof Map<?, ?> owner ? (String) owner.get("display_name") : "";
        String rawBody = answer.containsKey("body_markdown")
                ? (String) answer.get("body_markdown")
                : (String) answer.get("body");
        return LinkUpdate.of(
                fetchQuestionTitle(questionId), author != null ? author : "", createdAt, rawBody, createdAt);
    }

    private String fetchQuestionTitle(long questionId) {
        try {
            Map<String, Object> body = stackoverflowRestClient
                    .get()
                    .uri(QUESTION_URI, questionId)
                    .retrieve()
                    .body(MAP_TYPE);
            if (body == null) {
                return "";
            }
            Object itemsObj = body.get("items");
            if (!(itemsObj instanceof List<?> items) || items.isEmpty()) {
                return "";
            }
            if (!(items.getFirst() instanceof Map<?, ?> question)) {
                return "";
            }
            Object title = question.get("title");
            return title instanceof String s ? s : "";
        } catch (Exception e) {
            log.atWarn().addKeyValue("questionId", questionId).setCause(e).log("Failed to fetch question title");
            return "";
        }
    }
}
