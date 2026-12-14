package ma.enset.aiagentservice.web;

import lombok.RequiredArgsConstructor;
import ma.enset.aiagentservice.agents.BillingAiAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AiAgentController {

    private final BillingAiAgent billingAiAgent;

    @GetMapping("/ai/ask")
    public String ask(
            @RequestParam(defaultValue = "web-default") String chatId,
            @RequestParam String question) {
        return billingAiAgent.ask(chatId, question);
    }
}
