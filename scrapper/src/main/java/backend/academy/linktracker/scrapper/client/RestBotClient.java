package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.bot", name = "protocol", havingValue = "rest", matchIfMissing = true)
public class RestBotClient implements BotNotifierClient {

    private final RestClient botRestClient;

    @Override
    public void sendUpdate(LinkUpdateRequest request) {
        botRestClient.post().uri("/updates").body(request).retrieve().toBodilessEntity();
        log.atInfo()
                .addKeyValue("url", request.url())
                .addKeyValue("chatCount", request.tgChatIds().size())
                .log("Update sent to bot via REST");
    }
}
