package com.telusko.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SuppressWarnings("removal")
@RestController
public class AdvisorController
{

    private GoogleGenAiChatModel chatModel;
    private final ChatClient chatClient;
    ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public AdvisorController(ChatClient.Builder builder) {
        this.chatClient = builder.
                defaultAdvisors
                        (MessageChatMemoryAdvisor
                                .builder(chatMemory).build()).build();
    }


    @GetMapping("/api/v2/{message}")
    public ResponseEntity<String> getAnswer(@PathVariable("message") String message,@RequestParam(defaultValue = "default") String conversationId)
    {

        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .chatResponse();

        String model = chatResponse.getMetadata().getModel();
        System.out.println(model);

        String response = chatResponse.getResult()
                .getOutput()
                .getText();

        return new ResponseEntity(response, HttpStatus.OK);
    }



}
