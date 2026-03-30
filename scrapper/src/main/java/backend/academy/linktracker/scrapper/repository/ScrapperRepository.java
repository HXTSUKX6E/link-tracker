package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.domain.TrackedLink;
import java.time.Instant;
import java.util.List;

public interface ScrapperRepository {

    boolean registerChat(long chatId);

    boolean deleteChat(long chatId);

    boolean chatExists(long chatId);

    TrackedLink addLink(long chatId, String url, List<String> tags, List<String> filters);

    TrackedLink removeLink(long chatId, String url);

    List<TrackedLink> getLinksByChat(long chatId);

    List<TrackedLink> getAllTrackedLinks();

    void updateLastUpdatedAt(long linkId, Instant lastUpdatedAt);
}
