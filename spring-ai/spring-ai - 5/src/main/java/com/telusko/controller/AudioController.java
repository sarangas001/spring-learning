package com.telusko.controller;

import com.google.genai.gaos.utils.Multipart;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.google.genai.tts.GoogleGenAiAudioSpeechOptions;
import org.springframework.ai.google.genai.tts.GoogleGenAiTextToSpeechModel;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class AudioController
{
    private final GoogleGenAiTextToSpeechModel  speechModel;
    private final ChatClient chatClient;

    public AudioController(GoogleGenAiTextToSpeechModel speechModel, GoogleGenAiChatModel chatModel)
    {
        this.speechModel = speechModel;
        this.chatClient = ChatClient.create(chatModel);
    }

    @PostMapping("/api/speech-to-text")
    public String speechText(@RequestPart MultipartFile audio)
    {
        return chatClient.prompt()
                .user(u -> u.
                        text("Transcribe this audio. Return only the spoken words.")
                        .media(MimeTypeUtils.parseMimeType(audio.getContentType()), audio.getResource()
                        ))
                .call()
                .content();
    }

    @PostMapping("/api/text-to-speech")
    public byte[] textToSpeech(@RequestParam String text )
    {
        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text);
        return speechModel.call(prompt)
                .getResult()
                .getOutput();
    }

}
