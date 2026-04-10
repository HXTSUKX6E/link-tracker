package backend.academy.linktracker.scrapper.dto;

import java.time.Instant;

public record LinkUpdate(String title, String author, Instant createdAt, String bodyPreview, Instant newTimestamp) {

    private static final int MAX_PREVIEW = 200;

    public static LinkUpdate of(String title, String author, Instant createdAt, String rawBody, Instant newTimestamp) {
        String preview = rawBody == null ? "" : rawBody.substring(0, Math.min(rawBody.length(), MAX_PREVIEW));
        return new LinkUpdate(title, author, createdAt, preview, newTimestamp);
    }
}
