package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.domain.TrackedLink;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryScrapperRepository {

    private final Set<Long> chats = ConcurrentHashMap.newKeySet();
    private final Map<String, TrackedLink> linksByUrl = new ConcurrentHashMap<>();
    private final Map<Long, Set<String>> linksByChat = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0L);

    public boolean registerChat(long chatId) {
        linksByChat.putIfAbsent(chatId, ConcurrentHashMap.newKeySet());
        return chats.add(chatId);
    }

    public boolean deleteChat(long chatId) {
        if (!chats.remove(chatId)) {
            return false;
        }
        Set<String> urls = linksByChat.remove(chatId);
        if (urls != null) {
            for (String url : urls) {
                TrackedLink link = linksByUrl.get(url);
                if (link != null) {
                    link.removeChat(chatId);
                    if (link.getChatIds().isEmpty()) {
                        linksByUrl.remove(url);
                    }
                }
            }
        }
        return true;
    }

    public boolean chatExists(long chatId) {
        return chats.contains(chatId);
    }

    public TrackedLink addLink(long chatId, String url, List<String> tags, List<String> filters) {
        TrackedLink link = linksByUrl.computeIfAbsent(
                url,
                key -> new TrackedLink(
                        idGenerator.incrementAndGet(),
                        key,
                        tags == null ? List.of() : tags,
                        filters == null ? List.of() : filters));

        Set<String> chatLinks = linksByChat.computeIfAbsent(chatId, it -> ConcurrentHashMap.newKeySet());
        if (!chatLinks.add(url)) {
            throw new IllegalStateException("already tracked");
        }
        link.addChat(chatId);
        return link;
    }

    public TrackedLink removeLink(long chatId, String url) {
        Set<String> chatLinks = linksByChat.get(chatId);
        if (chatLinks == null || !chatLinks.remove(url)) {
            return null;
        }
        TrackedLink link = linksByUrl.get(url);
        if (link != null) {
            link.removeChat(chatId);
            if (link.getChatIds().isEmpty()) {
                linksByUrl.remove(url);
            }
        }
        return link;
    }

    public List<TrackedLink> getLinksByChat(long chatId) {
        Set<String> urls = linksByChat.getOrDefault(chatId, Set.of());
        List<TrackedLink> result = new ArrayList<>();
        for (String url : urls) {
            TrackedLink link = linksByUrl.get(url);
            if (link != null) {
                result.add(link);
            }
        }
        return result;
    }

    public List<TrackedLink> getAllTrackedLinks() {
        return new ArrayList<>(linksByUrl.values());
    }

    public Set<Long> getChatsForLink(String url) {
        TrackedLink link = linksByUrl.get(url);
        return link == null ? Set.of() : new HashSet<>(link.getChatIds());
    }
}
