package ma.enset.aiagentservice.bots;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import ma.enset.aiagentservice.agents.BillingAiAgent;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnExpression("!'${discord.bot.token:}'.isEmpty()")
public class DiscordBotListener extends ListenerAdapter {

    private final BillingAiAgent billingAiAgent;

    @Value("${discord.bot.token}")
    private String discordToken;

    @PostConstruct
    public void init() {
        JDABuilder.createDefault(discordToken)
                .enableIntents(GatewayIntent.GUILD_MESSAGES, GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(this)
                .build();
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String conversationId = "discord-" + event.getChannel().getId();
        String userMessage = event.getMessage().getContentRaw();

        event.getChannel().sendTyping().queue();
        String reply = billingAiAgent.ask(conversationId, userMessage);

        // Discord caps messages at 2000 characters
        if (reply.length() > 1950) {
            reply = reply.substring(0, 1950) + "...";
        }
        event.getChannel().sendMessage(reply).queue();
    }
}
