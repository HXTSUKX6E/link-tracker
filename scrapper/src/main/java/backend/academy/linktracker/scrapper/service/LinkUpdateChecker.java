package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import java.time.Instant;
import java.util.Optional;

public interface LinkUpdateChecker {

    boolean supports(String url);

    Optional<LinkUpdate> check(String url, Instant since);
}
