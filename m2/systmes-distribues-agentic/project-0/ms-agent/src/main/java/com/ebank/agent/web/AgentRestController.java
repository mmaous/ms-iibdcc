package com.ebank.agent.web;

import com.ebank.agent.agents.EbankAiAgent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentRestController {

    private final EbankAiAgent ebankAiAgent;

    @GetMapping("/chat")
    public String chat(@RequestParam String query,
                       @RequestParam(defaultValue = "default-session") String conversationId) {
        return ebankAiAgent.chat(query, conversationId);
    }

    @GetMapping(value = "/chatStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam String query,
                                   @RequestParam(defaultValue = "default-session") String conversationId) {
        return ebankAiAgent.chatStream(query, conversationId);
    }
}
