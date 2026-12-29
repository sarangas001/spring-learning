package com.telusko.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TeluskoController
{
//    private final GoogleGenAiChatModel chatModel;
//
//    public TeluskoController(GoogleGenAiChatModel chatModel) {
//        this.chatModel = chatModel;
//    }
//
//    @GetMapping("/api/answer/{message}")
//    public String getAnswer(@PathVariable("message") String message)
//    {
//        String response = chatModel.call(message);
//        return response;
//    }

    private GoogleGenAiChatModel chatModel;
    private final ChatClient chatClient;

    public TeluskoController(GoogleGenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("/api/answer/{message}")
    public ResponseEntity<String> getAnswer(@PathVariable("message") String message)
    {

//        String response = chatClient.prompt(message)
//                .call()
//                .content();

        ChatResponse chatResponse = chatClient.prompt(message)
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
