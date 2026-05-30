package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.configuration.AiAgentProperties;
import backend.academy.linktracker.ai.kafka.ProcessedUpdateProducer;
import com.example.notification.LinkUpdateEvent;
import com.example.notification.ProcessedUpdateEvent;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateProcessorService {

    private final FilterService filterService;
    private final SummarizationService summarizationService;
    private final ProcessedUpdateProducer producer;
    private final AiAgentProperties properties;

    public void process(LinkUpdateEvent event) {
        String author = event.getAuthor();
        String description = event.getDescription();

        if (!filterService.shouldProcess(description, author)) {
            log.atInfo()
                    .addKeyValue("id", event.getId())
                    .addKeyValue("author", author)
                    .log("Update filtered out, skipping");
            return;
        }

        String processedDescription = maybeSupmarize(description);

        var processed = ProcessedUpdateEvent.newBuilder()
                .setId(event.getId())
                .setUrl(event.getUrl())
                .setDescription(processedDescription)
                .setTgChatIds(new ArrayList<>(event.getTgChatIds()))
                .setPriority("NORMAL")
                .build();

        producer.publish(processed);

        log.atInfo()
                .addKeyValue("id", event.getId())
                .addKeyValue("summarized", !processedDescription.equals(description))
                .log("Update processed and forwarded");
    }

    private String maybeSupmarize(String description) {
        int threshold = properties.summarization().threshold();
        if (description.length() > threshold) {
            return summarizationService.summarize(description);
        }
        return description;
    }
}
