package com.ebank.agent.bots;

import com.ebank.agent.agents.EbankAiAgent;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "discord.bot.enabled", havingValue = "true")
public class DiscordBotListener extends ListenerAdapter {

    private final EbankAiAgent ebankAiAgent;
    private final String botToken;
    private final String prefix;
    private JDA jda;

    public DiscordBotListener(EbankAiAgent ebankAiAgent,
                              @Value("${discord.bot.token}") String botToken,
                              @Value("${discord.bot.prefix:!ebank}") String prefix) {
        this.ebankAiAgent = ebankAiAgent;
        this.botToken = botToken;
        this.prefix = prefix;
    }

    @PostConstruct
    public void start() throws InterruptedException {
        this.jda = JDABuilder.createDefault(botToken)
                .enableIntents(
                        GatewayIntent.GUILD_MESSAGES,
                        GatewayIntent.DIRECT_MESSAGES,
                        GatewayIntent.MESSAGE_CONTENT
                )
                .addEventListeners(this)
                .build()
                .awaitReady();
        log.info("Discord Bot connected as {}", jda.getSelfUser().getAsTag());
    }

    @PreDestroy
    public void stop() {
        if (jda != null) {
            jda.shutdown();
        }
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) {
            return;
        }

        String rawMessage = event.getMessage().getContentRaw().trim();
        boolean isDm = event.isFromType(ChannelType.PRIVATE);

        if (!isDm && !rawMessage.startsWith(prefix)) {
            return;
        }

        String query = isDm ? rawMessage : rawMessage.substring(prefix.length()).trim();
        if (query.isEmpty()) {
            return;
        }

        String conversationId = "discord-" + event.getChannel().getId();
        event.getChannel().sendTyping().queue();

        try {
            String response = ebankAiAgent.chat(query, conversationId);
            sendChunked(event, response);
        } catch (Exception e) {
            log.error("Error processing Discord message", e);
            event.getChannel().sendMessage("An error occurred while processing your banking request.").queue();
        }
    }

    private void sendChunked(MessageReceivedEvent event, String text) {
        int maxLen = 1950;
        for (int i = 0; i < text.length(); i += maxLen) {
            event.getChannel().sendMessage(text.substring(i, Math.min(text.length(), i + maxLen))).queue();
        }
    }
}
