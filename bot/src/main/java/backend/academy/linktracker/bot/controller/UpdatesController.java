package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/updates")
@RequiredArgsConstructor
public class UpdatesController {

    private final TelegramBot bot;

    @PostMapping
    public ResponseEntity<Void> sendUpdate(@Valid @RequestBody LinkUpdate update) {
        List<Long> chatIds = update.tgChatIds();
        for (Long chatId : chatIds) {
            bot.execute(new SendMessage(chatId, "Обнаружено обновление: " + update.url()));
        }
        log.atInfo().addKeyValue("link", update.url()).addKeyValue("chatCount", chatIds.size()).log("Update sent");
        return ResponseEntity.ok().build();
    }
}
