package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.StackoverflowClient;
import backend.academy.linktracker.scrapper.domain.TrackedLink;
import backend.academy.linktracker.scrapper.repository.InMemoryScrapperRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class LinkUpdateSchedulerTest {

    @Test
    void handlesExternalApiErrorsWithoutCrash() {
        InMemoryScrapperRepository repository = mock(InMemoryScrapperRepository.class);
        GithubClient githubClient = mock(GithubClient.class);
        StackoverflowClient stackoverflowClient = mock(StackoverflowClient.class);
        BotClient botClient = mock(BotClient.class);

        TrackedLink githubLink = new TrackedLink(1L, "https://github.com/u/r", List.of(), List.of());
        TrackedLink soLink = new TrackedLink(2L, "https://stackoverflow.com/questions/123/a", List.of(), List.of());
        when(repository.getAllTrackedLinks()).thenReturn(List.of(githubLink, soLink));

        when(githubClient.fetchLastUpdated("u", "r")).thenThrow(new RuntimeException("github failed"));
        when(stackoverflowClient.fetchLastUpdated(123L)).thenThrow(new RuntimeException("so failed"));

        LinkUpdateScheduler scheduler =
                new LinkUpdateScheduler(repository, githubClient, stackoverflowClient, botClient);

        assertDoesNotThrow(scheduler::checkLinks);
    }

    @Test
    void sendsUpdateOnlyForChangedLinks() {
        InMemoryScrapperRepository repository = mock(InMemoryScrapperRepository.class);
        GithubClient githubClient = mock(GithubClient.class);
        StackoverflowClient stackoverflowClient = mock(StackoverflowClient.class);
        BotClient botClient = mock(BotClient.class);

        TrackedLink githubLink = new TrackedLink(1L, "https://github.com/u/r", List.of("work"), List.of());
        githubLink.addChat(100L);
        githubLink.addChat(101L);
        TrackedLink stackoverflowLink =
                new TrackedLink(2L, "https://stackoverflow.com/questions/123/test", List.of(), List.of());
        stackoverflowLink.addChat(102L);

        when(repository.getAllTrackedLinks()).thenReturn(List.of(githubLink, stackoverflowLink));
        when(githubClient.fetchLastUpdated("u", "r")).thenReturn(Instant.now().plusSeconds(60));
        when(stackoverflowClient.fetchLastUpdated(123L)).thenReturn(Instant.EPOCH);

        LinkUpdateScheduler scheduler =
                new LinkUpdateScheduler(repository, githubClient, stackoverflowClient, botClient);
        scheduler.checkLinks();

        verify(botClient)
                .sendUpdate(argThat(update -> update.id() == 1L
                        && update.url().equals("https://github.com/u/r")
                        && update.description().equals("Найдено обновление")
                        && update.tgChatIds().size() == 2
                        && update.tgChatIds().containsAll(List.of(100L, 101L))));
        verify(botClient, never())
                .sendUpdate(argThat(update ->
                        update.id() == 2L && update.url().equals("https://stackoverflow.com/questions/123/test")));
    }

    @Test
    void doesNotSendUpdateWhenTimestampNotChanged() {
        InMemoryScrapperRepository repository = mock(InMemoryScrapperRepository.class);
        GithubClient githubClient = mock(GithubClient.class);
        StackoverflowClient stackoverflowClient = mock(StackoverflowClient.class);
        BotClient botClient = mock(BotClient.class);

        TrackedLink githubLink = new TrackedLink(1L, "https://github.com/u/r", List.of(), List.of());
        githubLink.addChat(42L);
        when(repository.getAllTrackedLinks()).thenReturn(List.of(githubLink));
        when(githubClient.fetchLastUpdated("u", "r")).thenReturn(Instant.EPOCH);

        LinkUpdateScheduler scheduler =
                new LinkUpdateScheduler(repository, githubClient, stackoverflowClient, botClient);
        scheduler.checkLinks();

        verifyNoInteractions(botClient);
    }
}
