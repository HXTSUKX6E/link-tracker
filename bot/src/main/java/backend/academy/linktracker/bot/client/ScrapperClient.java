package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class ScrapperClient {

    private static final String TG_CHAT_HEADER = "Tg-Chat-Id";
    private static final String CB_NAME = "scrapper";

    private final RestClient scrapperRestClient;

    @Retry(name = "scrapper")
    @CircuitBreaker(name = CB_NAME)
    public void registerChat(long chatId) {
        scrapperRestClient.post().uri("/tg-chat/{id}", chatId).retrieve().toBodilessEntity();
    }

    @Retry(name = "scrapper")
    @CircuitBreaker(name = CB_NAME)
    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        return scrapperRestClient
                .post()
                .uri("/links")
                .header(TG_CHAT_HEADER, String.valueOf(chatId))
                .body(request)
                .retrieve()
                .body(LinkResponse.class);
    }

    @Retry(name = "scrapper")
    @CircuitBreaker(name = CB_NAME)
    public LinkResponse removeLink(long chatId, RemoveLinkRequest request) {
        return scrapperRestClient
                .method(org.springframework.http.HttpMethod.DELETE)
                .uri("/links")
                .header(TG_CHAT_HEADER, String.valueOf(chatId))
                .body(request)
                .retrieve()
                .body(LinkResponse.class);
    }

    @Retry(name = "scrapper")
    @CircuitBreaker(name = CB_NAME)
    public ListLinksResponse listLinks(long chatId) {
        ListLinksResponse response = scrapperRestClient
                .get()
                .uri("/links")
                .header(TG_CHAT_HEADER, String.valueOf(chatId))
                .retrieve()
                .body(ListLinksResponse.class);
        return Objects.requireNonNullElse(response, new ListLinksResponse(java.util.List.of(), 0));
    }
}
