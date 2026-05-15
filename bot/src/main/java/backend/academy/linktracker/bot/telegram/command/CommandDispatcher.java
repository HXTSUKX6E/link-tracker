package backend.academy.linktracker.bot.telegram.command;

import org.springframework.stereotype.Component;

@Component
public class CommandDispatcher {

    public static final String UNKNOWN =
            "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";

    private final CommandRegistry registry;

    public CommandDispatcher(CommandRegistry registry) {
        this.registry = registry;
    }

    public String dispatch(String text, long chatId) {
        String cmd = text.split("\\s+")[0];

        BotCommandHandler handler = registry.find(cmd);
        return handler != null ? handler.handle(chatId, text) : UNKNOWN;
    }

    public boolean isKnownCommand(String text) {
        return registry.find(text.split("\\s+")[0]) != null;
    }
}
