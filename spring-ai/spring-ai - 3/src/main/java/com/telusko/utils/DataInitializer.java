package com.telusko.utils;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer
{
     @Autowired
    private VectorStore vectorStore;

     @PostConstruct
    public void initData()
     {
         TextReader textReader = new TextReader(new ClassPathResource("product_details.txt"));


         TokenTextSplitter splitter = TokenTextSplitter.builder()
                 .withChunkSize(500)
                 .withChunkOverlap(50)
                 .build();



//         List<Document> docs = textReader.get();

         List<Document> docs = splitter.split(textReader.get());

         System.out.println("Added chunks: " + docs.size());
         docs.forEach(d -> System.out.println(d.getText()));

         vectorStore.add(docs);

     }
}
