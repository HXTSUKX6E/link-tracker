package backend.academy.linktracker.scrapper.service.checker;

import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.service.LinkUpdateChecker;
import backend.academy.linktracker.scrapper.util.LinkUrlParser;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GitHubLinkUpdateChecker implements LinkUpdateChecker {

    private final GithubClient githubClient;

    @Override
    public boolean supports(String url) {
        return LinkUrlParser.parseGitHubRepo(url).isPresent();
    }

    @Override
    public Optional<LinkUpdate> check(String url, Instant since) {
        return LinkUrlParser.parseGitHubRepo(url)
                .flatMap(repo -> githubClient.fetchLatestUpdate(repo.owner(), repo.repo(), since));
    }
}
