package ma.enset.aiagentservice.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;

@Component
public class BillingAiAgent {

    private final ChatClient chatClient;

    public BillingAiAgent(ChatClient.Builder builder,
                          ChatMemory chatMemory,
                          ToolCallbackProvider toolCallbackProvider) {
        this.chatClient = builder
                .defaultSystem("""
                        You are an intelligent Billing & E-Commerce AI Assistant.
                        You have access to MCP tools to inspect customers, products, and full invoices (bills).
                        Always present financial details, product breakdowns, and totals clearly in Markdown.
                        Ask for explicit user confirmation before creating new records.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }

    public String ask(String conversationId, String question) {
        return chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }
}
