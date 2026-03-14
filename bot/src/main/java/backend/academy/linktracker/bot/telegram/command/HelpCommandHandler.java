package backend.academy.linktracker.bot.telegram.command;

import java.util.Comparator;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HelpCommandHandler implements BotCommandHandler {

    private final CommandRegistry registry;

    @Override
    public String command() {
        return "/help";
    }

    @Override
    public String description() {
        return "вывод списка доступных команд";
    }

    @Override
    public String handle(long chatId, String text) {
        return registry.all().stream()
                .sorted(Comparator.comparing(BotCommandHandler::command))
                .map(h -> h.command() + " - " + h.description())
                .collect(Collectors.joining("\n"));
    }
}
