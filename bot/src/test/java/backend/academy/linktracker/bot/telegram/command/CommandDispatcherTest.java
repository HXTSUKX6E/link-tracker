package backend.academy.linktracker.bot.telegram.command;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.bot.repository.InMemoryUserStateRepository;
import backend.academy.linktracker.bot.repository.UserStateRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

class CommandDispatcherTest {

    private CommandDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        UserStateRepository repo = new InMemoryUserStateRepository();
        CommandRegistry tmpRegistry = new CommandRegistry(providerOf(List.of()));

        StartCommandHandler start = new StartCommandHandler(repo);
        HelpCommandHandler help = new HelpCommandHandler(tmpRegistry);

        CommandRegistry registry = new CommandRegistry(providerOf(List.of(start, help)));

        help = new HelpCommandHandler(registry);
        registry = new CommandRegistry(providerOf(List.of(start, help)));

        dispatcher = new CommandDispatcher(registry);
    }

    @Test
    void startCommand_returnsWelcomeMessage() {
        String response = dispatcher.dispatch("/start", 1L);

        assertThat(response.toLowerCase()).contains("добро пожаловать"); // подстрой под свой текст
    }

    @Test
    void helpCommand_containsCommands() {
        String response = dispatcher.dispatch("/help", 1L);

        assertThat(response).contains("/start").contains("/help");
    }

    @Test
    void unknownCommand_returnsErrorMessage() {
        String response = dispatcher.dispatch("/abracadabra", 1L);

        assertThat(response.toLowerCase()).contains("неизвестная команда");
    }

    private static <T> ObjectProvider<T> providerOf(List<T> items) {
        return new ObjectProvider<>() {
            @Override
            public T getObject(Object... args) {
                return items.get(0);
            }

            @Override
            public T getIfAvailable() {
                return items.isEmpty() ? null : items.get(0);
            }

            @Override
            public T getIfUnique() {
                return items.size() == 1 ? items.get(0) : null;
            }

            @Override
            public java.util.stream.Stream<T> stream() {
                return items.stream();
            }

            @Override
            public java.util.stream.Stream<T> orderedStream() {
                return items.stream();
            }
        };
    }
}
