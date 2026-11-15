package com.ebank.agent.bots;

import com.ebank.agent.agents.EbankAiAgent;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Slf4j
@Component
@ConditionalOnProperty(name = "telegram.bot.enabled", havingValue = "true")
public class TelegramBotHandler implements LongPollingSingleThreadUpdateConsumer {

    private final EbankAiAgent ebankAiAgent;
    private final String botToken;
    private final TelegramClient telegramClient;
    private TelegramBotsLongPollingApplication botsApplication;

    public TelegramBotHandler(EbankAiAgent ebankAiAgent,
                              @Value("${telegram.bot.token}") String botToken) {
        this.ebankAiAgent = ebankAiAgent;
        this.botToken = botToken;
        this.telegramClient = new OkHttpTelegramClient(botToken);
    }

    @PostConstruct
    public void start() throws Exception {
        botsApplication = new TelegramBotsLongPollingApplication();
        botsApplication.registerBot(botToken, this);
        log.info("Telegram Bot registered and listening for updates.");
    }

    @PreDestroy
    public void stop() throws Exception {
        if (botsApplication != null) {
            botsApplication.close();
        }
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        String chatId = update.getMessage().getChatId().toString();
        String userText = update.getMessage().getText();

        try {
            telegramClient.execute(SendChatAction.builder()
                    .chatId(chatId)
                    .action(ActionType.TYPING.toString())
                    .build());

            String response = ebankAiAgent.chat(userText, "tg-" + chatId);

            telegramClient.execute(SendMessage.builder()
                    .chatId(chatId)
                    .text(response)
                    .build());
        } catch (Exception e) {
            log.error("Error processing Telegram message for chatId={}", chatId, e);
        }
    }
}
