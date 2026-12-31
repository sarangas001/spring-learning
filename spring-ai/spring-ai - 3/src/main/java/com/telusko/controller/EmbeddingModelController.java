package com.telusko.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class EmbeddingModelController {
    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private VectorStore vectorStore;

    private GoogleGenAiChatModel chatModel;
    private final ChatClient chatClient;

    public EmbeddingModelController(GoogleGenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @PostMapping("/api/embeddings")
    public float[] embeddings(@RequestParam("text") String text)
    {
        return embeddingModel.embed(text);
    }

    @GetMapping("/api/products")
    public ResponseEntity<List<Document>> getProducts(@RequestParam("query") String query)
    {
//        return new ResponseEntity<>(vectorStore.similaritySearch(query), HttpStatus.OK);
        return new ResponseEntity<>(vectorStore.similaritySearch(SearchRequest.builder().query(query).topK(2).build()), HttpStatus.OK);
    }

    @GetMapping("/api/answer")
    public String getAnswerWithRAG(@RequestParam("query") String query)
    {
        return chatClient
                .prompt(query)
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .call()
                .content();
    }

}
