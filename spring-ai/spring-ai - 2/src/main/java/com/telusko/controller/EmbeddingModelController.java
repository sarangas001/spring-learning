package com.telusko.controller;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmbeddingModelController {
    @Autowired
    private EmbeddingModel embeddingModel;

    @PostMapping("/api/embeddings")
    public float[] embeddings(@RequestParam("text") String text)
    {
        return embeddingModel.embed(text);
    }
}
