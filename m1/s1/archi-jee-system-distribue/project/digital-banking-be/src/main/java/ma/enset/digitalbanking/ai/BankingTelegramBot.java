package ma.enset.digitalbanking.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class BankingTelegramBot implements SpringLongPollingBot {

    private final TelegramClient telegramClient;
    private final ChatClient chatClient;
    private final String botToken;

    public BankingTelegramBot(
            @Value("${telegram.bot.token}") String botToken, 
            ChatClient chatClient) {
        this.botToken = botToken;
        this.telegramClient = new OkHttpTelegramClient(botToken);
        this.chatClient = chatClient;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return updates -> {
            updates.forEach(update -> {
                if (update.hasMessage() && update.getMessage().hasText()) {
                    String userMessage = update.getMessage().getText();
                    long chatId = update.getMessage().getChatId();

                    try {
                        // Call Spring AI with the user's message
                        String aiResponse = chatClient.prompt()
                                .user(userMessage)
                                .call()
                                .content();

                        // Send the AI response back to Telegram
                        SendMessage responseMessage = SendMessage.builder()
                                .chatId(String.valueOf(chatId))
                                .text(aiResponse)
                                .build();

                        telegramClient.execute(responseMessage);
                        
                    } catch (TelegramApiException e) {
                        e.printStackTrace();
                    } catch (Exception e) {
                        e.printStackTrace();
                        try {
                            telegramClient.execute(SendMessage.builder()
                                    .chatId(String.valueOf(chatId))
                                    .text("Sorry, my AI systems are currently unavailable.")
                                    .build());
                        } catch (TelegramApiException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            });
        };
    }
}