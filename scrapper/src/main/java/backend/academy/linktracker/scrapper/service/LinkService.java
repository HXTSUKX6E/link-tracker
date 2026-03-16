package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.domain.TrackedLink;
import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.DuplicateLinkException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.repository.InMemoryScrapperRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final InMemoryScrapperRepository repository;

    public void registerChat(long chatId) {
        repository.registerChat(chatId);
    }

    public boolean deleteChat(long chatId) {
        return repository.deleteChat(chatId);
    }

    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        if (!repository.chatExists(chatId)) {
            throw new ChatNotFoundException();
        }
        try {
            TrackedLink link = repository.addLink(chatId, request.link(), request.tags(), request.filters());
            return toResponse(link);
        } catch (IllegalStateException ex) {
            throw new DuplicateLinkException();
        }
    }

    public LinkResponse removeLink(long chatId, RemoveLinkRequest request) {
        if (!repository.chatExists(chatId)) {
            throw new ChatNotFoundException();
        }
        TrackedLink link = repository.removeLink(chatId, request.link());
        if (link == null) {
            throw new LinkNotFoundException();
        }
        return toResponse(link);
    }

    public ListLinksResponse listLinks(long chatId) {
        if (!repository.chatExists(chatId)) {
            throw new ChatNotFoundException();
        }
        List<LinkResponse> links =
                repository.getLinksByChat(chatId).stream().map(this::toResponse).toList();
        return new ListLinksResponse(links, links.size());
    }

    private LinkResponse toResponse(TrackedLink link) {
        return new LinkResponse(link.getId(), link.getUrl(), link.getTags(), link.getFilters());
    }
}
