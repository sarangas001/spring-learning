package com.telusko.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.image.GoogleGenAiImageModel;
import org.springframework.ai.google.genai.image.GoogleGenAiImageOptions;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.boot.autoconfigure.ssl.SslProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

@RestController
public class ImageController
{
    private GoogleGenAiImageModel imageModel;
    private final ChatClient chatClient;
    private final RestClient restClient = RestClient.create();


    public ImageController(GoogleGenAiImageModel imageModel, ChatClient.Builder builder) {
        this.chatClient = builder.build();
        this.imageModel = imageModel;
    }
    
    // Free, no API key needed (limit: about 1 image per 45 seconds per IP)
    @GetMapping("/api/image/{prompt}")
    public ResponseEntity<?> generateImage(@PathVariable String prompt)
    {
        try
        {
            byte[] image = restClient.get()
                    .uri("https://image.pollinations.ai/prompt/{prompt}?width=768&height=768", prompt)
                    .retrieve()
                    .body(byte[].class);
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image);
        }
        catch (HttpClientErrorException e)
        {
            // Pollinations sends 402 with FREE_LIMIT when the free limit is reached
            if (!e.getResponseBodyAsString().contains("FREE_LIMIT"))
                throw e;

            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Free limit reached: 1 image every 45 seconds. Please wait and try again.");
        }
    }

    // Gemini image models are not in the free tier: needs billing enabled
    @GetMapping("/api/image/gemini/{prompt}")
    public String generateImageWithGemini(@PathVariable String prompt) throws IOException {
        ImagePrompt promptImage = new ImagePrompt(prompt, GoogleGenAiImageOptions.
                builder().imageSize("1024x1024").aspectRatio("16:9")
                .build());
        ImageResponse response = imageModel.call(promptImage);
//        return response.getResult().getOutput().getUrl();
        String json = response.getResult().getOutput().getB64Json();
        byte[] imageBytes = Base64.getDecoder().decode(json);
        Files.write(Paths.get("generated_image.png"), imageBytes);
        return "Image id generated";
    }

    @PostMapping("/api/describe")
    public String describeImage(@RequestParam String query, @RequestPart MultipartFile file)
    {
        return chatClient.prompt().user(us -> us.text(query)
                .media(MimeTypeUtils.IMAGE_JPEG, file.getResource()))
                .call()
                .content();
    }
    
}
