package com.telusko.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class TeluskoController
{

    private GoogleGenAiChatModel chatModel;
    private final ChatClient chatClient;

    public TeluskoController(GoogleGenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("/api/answer/{message}")
    public ResponseEntity<String> getAnswer(@PathVariable("message") String message)
    {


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

    @PostMapping("/api/recommend")
    public ResponseEntity<String> recommend(@RequestParam String type, @RequestParam String year, @RequestParam String lang)
    {
        String temp = """ 
                I want to watch a {type} movie tonight with good rating, \s
                looking for movies around this year {year}. \s
                The language im looking for is {lang}.
                Suggest one specific movie and tell me the casr and length of the movie.
                
                response format should be:
                1. Movie Name
                2. basic plot
                3. cast
                4. length
                5. IMDB rating
                
                """;

        PromptTemplate promptTemplate = new PromptTemplate(temp);

        Prompt prompt = promptTemplate.create(Map.of(
                "type", type,
                "year", year,
                "lang", lang
        ));

        String response = chatClient.prompt(prompt)
                .call()
                .content();

        return new ResponseEntity<>(response, HttpStatus.OK);

    }

}
