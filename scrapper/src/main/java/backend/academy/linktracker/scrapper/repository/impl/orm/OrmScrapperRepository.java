package backend.academy.linktracker.scrapper.repository.impl.orm;

import backend.academy.linktracker.scrapper.domain.TrackedLink;
import backend.academy.linktracker.scrapper.exception.DuplicateLinkException;
import backend.academy.linktracker.scrapper.repository.ScrapperRepository;
import backend.academy.linktracker.scrapper.repository.impl.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.repository.impl.orm.entity.ChatLinkEntity;
import backend.academy.linktracker.scrapper.repository.impl.orm.entity.ChatLinkKey;
import backend.academy.linktracker.scrapper.repository.impl.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.repository.impl.orm.repository.ChatJpaRepository;
import backend.academy.linktracker.scrapper.repository.impl.orm.repository.ChatLinkJpaRepository;
import backend.academy.linktracker.scrapper.repository.impl.orm.repository.LinkJpaRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "app.database-access-type", havingValue = "orm")
public class OrmScrapperRepository implements ScrapperRepository {

    private final ChatJpaRepository chatRepository;
    private final LinkJpaRepository linkRepository;
    private final ChatLinkJpaRepository chatLinkRepository;

    public OrmScrapperRepository(
            ChatJpaRepository chatRepository,
            LinkJpaRepository linkRepository,
            ChatLinkJpaRepository chatLinkRepository) {
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
        this.chatLinkRepository = chatLinkRepository;
    }

    @Override
    public boolean registerChat(long chatId) {
        if (chatRepository.existsById(chatId)) {
            return false;
        }
        chatRepository.save(new ChatEntity(chatId));
        return true;
    }

    @Override
    @Transactional
    public boolean deleteChat(long chatId) {
        if (!chatRepository.existsById(chatId)) {
            return false;
        }
        chatLinkRepository.deleteAllByIdChatId(chatId);
        chatRepository.deleteById(chatId);
        deleteOrphanLinks();
        return true;
    }

    @Override
    public boolean chatExists(long chatId) {
        return chatRepository.existsById(chatId);
    }

    @Override
    @Transactional
    public TrackedLink addLink(long chatId, String url, List<String> tags, List<String> filters) {
        LinkEntity link = linkRepository.findByUrl(url).orElseGet(() -> {
            LinkEntity entity = new LinkEntity();
            entity.setUrl(url);
            entity.setTags(join(tags));
            entity.setFilters(join(filters));
            entity.setLastUpdatedAt(Instant.EPOCH);
            return linkRepository.save(entity);
        });

        if (chatLinkRepository.existsByIdChatIdAndIdLinkId(chatId, link.getId())) {
            throw new DuplicateLinkException("already tracked");
        }
        chatLinkRepository.save(new ChatLinkEntity(new ChatLinkKey(chatId, link.getId())));
        return toTracked(link, List.of(chatId));
    }

    @Override
    @Transactional
    public TrackedLink removeLink(long chatId, String url) {
        LinkEntity link = linkRepository.findByUrl(url).orElse(null);
        if (link == null) {
            return null;
        }
        ChatLinkKey key = new ChatLinkKey(chatId, link.getId());
        if (!chatLinkRepository.existsById(key)) {
            return null;
        }
        chatLinkRepository.deleteById(key);
        List<Long> chats = chatLinkRepository.findAllByIdLinkId(link.getId()).stream()
                .map(rel -> rel.getId().getChatId())
                .toList();
        if (chats.isEmpty()) {
            linkRepository.deleteById(link.getId());
        }

        TrackedLink trackedLink = toTracked(link, new ArrayList<>(chats));
        trackedLink.removeChat(chatId);
        return trackedLink;
    }

    @Override
    public List<TrackedLink> getLinksByChat(long chatId) {
        List<ChatLinkEntity> relations = chatLinkRepository.findAllByIdChatId(chatId);
        if (relations.isEmpty()) {
            return List.of();
        }
        List<Long> linkIds =
                relations.stream().map(relation -> relation.getId().getLinkId()).toList();
        Map<Long, LinkEntity> linksById = new HashMap<>();
        linkRepository.findAllById(linkIds).forEach(link -> linksById.put(link.getId(), link));

        List<TrackedLink> result = new ArrayList<>();
        for (Long linkId : linkIds) {
            LinkEntity link = linksById.get(linkId);
            if (link != null) {
                result.add(toTracked(link, List.of(chatId)));
            }
        }
        return result;
    }

    @Override
    public List<TrackedLink> getAllTrackedLinks() {
        List<ChatLinkEntity> relations = chatLinkRepository.findAll();
        Map<Long, List<Long>> chatsByLink = new HashMap<>();
        for (ChatLinkEntity relation : relations) {
            chatsByLink
                    .computeIfAbsent(relation.getId().getLinkId(), it -> new ArrayList<>())
                    .add(relation.getId().getChatId());
        }

        List<TrackedLink> result = new ArrayList<>();
        for (LinkEntity link : linkRepository.findAll()) {
            List<Long> chats = chatsByLink.getOrDefault(link.getId(), List.of());
            if (!chats.isEmpty()) {
                result.add(toTracked(link, chats));
            }
        }
        return result;
    }

    @Override
    public void updateLastUpdatedAt(long linkId, Instant lastUpdatedAt) {
        linkRepository.findById(linkId).ifPresent(link -> {
            link.setLastUpdatedAt(lastUpdatedAt);
            linkRepository.save(link);
        });
    }

    private void deleteOrphanLinks() {
        for (LinkEntity link : linkRepository.findAll()) {
            if (chatLinkRepository.findAllByIdLinkId(link.getId()).isEmpty()) {
                linkRepository.deleteById(link.getId());
            }
        }
    }

    private TrackedLink toTracked(LinkEntity entity, List<Long> chats) {
        TrackedLink trackedLink =
                new TrackedLink(entity.getId(), entity.getUrl(), split(entity.getTags()), split(entity.getFilters()));
        trackedLink.updateTimestamp(entity.getLastUpdatedAt());
        chats.forEach(trackedLink::addChat);
        return trackedLink;
    }

    private String join(List<String> values) {
        return values == null || values.isEmpty() ? "" : String.join(",", values);
    }

    private List<String> split(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        String[] items = value.split(",");
        List<String> out = new ArrayList<>(items.length);
        for (String item : items) {
            if (!item.isBlank()) {
                out.add(item.trim());
            }
        }
        return out;
    }
}
