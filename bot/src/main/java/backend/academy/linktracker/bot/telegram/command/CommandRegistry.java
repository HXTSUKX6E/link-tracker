package backend.academy.linktracker.bot.telegram.command;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class CommandRegistry {

    private final ObjectProvider<BotCommandHandler> handlersProvider;

    private volatile Map<String, BotCommandHandler> byCommand; // lazy cache

    public CommandRegistry(ObjectProvider<BotCommandHandler> handlersProvider) {
        this.handlersProvider = handlersProvider;
    }

    private Map<String, BotCommandHandler> map() {
        Map<String, BotCommandHandler> local = byCommand;
        if (local == null) {
            synchronized (this) {
                local = byCommand;
                if (local == null) {
                    local = handlersProvider.stream()
                            .collect(Collectors.toUnmodifiableMap(
                                    BotCommandHandler::command, Function.identity(), (a, b) -> a));
                    byCommand = local;
                }
            }
        }
        return local;
    }

    public BotCommandHandler find(String command) {
        return map().get(command);
    }

    public Collection<BotCommandHandler> all() {
        return map().values();
    }
}
