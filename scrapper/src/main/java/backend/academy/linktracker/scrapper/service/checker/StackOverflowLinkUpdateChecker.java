package backend.academy.linktracker.scrapper.service.checker;

import backend.academy.linktracker.scrapper.client.StackoverflowClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.service.LinkUpdateChecker;
import backend.academy.linktracker.scrapper.util.LinkUrlParser;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StackOverflowLinkUpdateChecker implements LinkUpdateChecker {

    private final StackoverflowClient stackoverflowClient;

    @Override
    public boolean supports(String url) {
        return LinkUrlParser.parseStackOverflowQuestionId(url).isPresent();
    }

    @Override
    public Optional<LinkUpdate> check(String url, Instant since) {
        return LinkUrlParser.parseStackOverflowQuestionId(url).stream()
                .mapToObj(id -> stackoverflowClient.fetchLatestAnswer(id, since))
                .findFirst()
                .orElse(Optional.empty());
    }
}
