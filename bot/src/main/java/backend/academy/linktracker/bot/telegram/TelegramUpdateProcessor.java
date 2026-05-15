package backend.academy.linktracker.bot.telegram;

import backend.academy.linktracker.bot.telegram.command.CommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramUpdateProcessor {

    private final TelegramBot bot;
    private final CommandDispatcher dispatcher;

    public void process(Update update) {
        Message msg = update.message();
        if (msg == null || msg.text() == null) {
            return;
        }

        long chatId = msg.chat().id();
        String text = msg.text().trim();

        String reply = dispatcher.dispatch(text, chatId);

        log.atInfo().addKeyValue("chatId", chatId).addKeyValue("text", text).log("Incoming message");

        bot.execute(new SendMessage(chatId, reply));
    }
}
