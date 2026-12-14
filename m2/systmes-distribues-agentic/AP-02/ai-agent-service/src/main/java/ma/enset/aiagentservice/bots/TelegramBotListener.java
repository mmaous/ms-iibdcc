package ma.enset.aiagentservice.bots;

import ma.enset.aiagentservice.agents.BillingAiAgent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
@ConditionalOnExpression("!'${telegram.bot.token:}'.isEmpty()")
public class TelegramBotListener implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {

    private final BillingAiAgent billingAiAgent;
    private final TelegramClient telegramClient;
    private final String botToken;

    public TelegramBotListener(BillingAiAgent billingAiAgent,
                               @Value("${telegram.bot.token}") String botToken) {
        this.billingAiAgent = billingAiAgent;
        this.botToken = botToken;
        this.telegramClient = new OkHttpTelegramClient(botToken);
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();
            String question = update.getMessage().getText();

            String reply = billingAiAgent.ask("telegram-" + chatId, question);
            SendMessage message = SendMessage.builder()
                    .chatId(chatId)
                    .text(reply)
                    .build();
            try {
                telegramClient.execute(message);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }
    }
}
