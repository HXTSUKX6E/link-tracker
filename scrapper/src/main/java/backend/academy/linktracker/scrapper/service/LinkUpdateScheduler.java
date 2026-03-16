package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.StackoverflowClient;
import backend.academy.linktracker.scrapper.domain.TrackedLink;
import backend.academy.linktracker.scrapper.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.repository.InMemoryScrapperRepository;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateScheduler {

    private final InMemoryScrapperRepository repository;
    private final GithubClient githubClient;
    private final StackoverflowClient stackoverflowClient;
    private final BotClient botClient;

    @Scheduled(fixedDelayString = "${app.scheduler.delay:60000}")
    public void checkLinks() {
        for (TrackedLink link : repository.getAllTrackedLinks()) {
            Instant externalUpdated = resolveLastUpdated(link.getUrl());
            if (externalUpdated.isAfter(link.getLastUpdatedAt())) {
                link.updateTimestamp(externalUpdated);
                botClient.sendUpdate(new LinkUpdateRequest(
                        link.getId(), link.getUrl(), "Найдено обновление", new ArrayList<>(link.getChatIds())));
            }
        }
        log.atDebug()
                .addKeyValue("trackedLinks", repository.getAllTrackedLinks().size())
                .log("Links checked");
    }

    private Instant resolveLastUpdated(String url) {
        try {
            URI uri = URI.create(url);
            if (uri.getHost() != null && uri.getHost().contains("github.com")) {
                List<String> segments = splitPath(uri.getPath());
                if (segments.size() >= 2) {
                    return githubClient.fetchLastUpdated(segments.get(0), segments.get(1));
                }
            }
            if (uri.getHost() != null && uri.getHost().contains("stackoverflow.com")) {
                List<String> segments = splitPath(uri.getPath());
                int idx = segments.indexOf("questions");
                if (idx >= 0 && segments.size() > idx + 1) {
                    return stackoverflowClient.fetchLastUpdated(Long.parseLong(segments.get(idx + 1)));
                }
            }
        } catch (Exception e) {
            log.atWarn().addKeyValue("url", url).setCause(e).log("Failed to check link update");
        }
        return Instant.EPOCH;
    }

    private List<String> splitPath(String path) {
        String[] raw = path.split("/");
        List<String> out = new ArrayList<>();
        for (String p : raw) {
            if (!p.isBlank()) {
                out.add(p);
            }
        }
        return out;
    }
}
