package backend.academy.linktracker.bot.grpc;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramUpdateNotifier implements UpdateNotifier {

    private final TelegramBot bot;

    @Override
    public void notifyUpdate(LinkUpdate update) {
        List<Long> chatIds = update.tgChatIds();

        for (Long chatId : chatIds) {
            bot.execute(new SendMessage(chatId.longValue(), "Обнаружено обновление: " + update.url()));
        }

        log.atInfo()
                .addKeyValue("link", update.url())
                .addKeyValue("chatCount", chatIds.size())
                .log("gRPC update sent");
    }
}
