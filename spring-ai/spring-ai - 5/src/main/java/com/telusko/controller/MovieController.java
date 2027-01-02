package com.telusko.controller;

import com.telusko.model.Movie;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Structured Output Converting

@RestController
public class MovieController
{

    private final ChatClient chatClient;


    public MovieController(GoogleGenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("/api/movies")
    public List<String> getMovies(@RequestParam String name)
    {
        List<String> movies = chatClient.prompt()
                .user(u -> u.text("List top 5 movies {name}").param("name", name))
                .call()
                .entity(new ListOutputConverter(new DefaultConversionService()));
        return movies;
    }

    @GetMapping("/api/movie")
    public Movie getMoviesDetails(@RequestParam String name)
    {
        BeanOutputConverter<Movie> outCon = new BeanOutputConverter<>(Movie.class);

        Movie movie = chatClient.prompt()
                .user(u -> u.text("Give me details of the movie {name}").param("name", name))
                .call()
                .entity(new BeanOutputConverter<Movie>(Movie.class));
        return movie;
    }

    @GetMapping("/api/moviesList")
    public List<Movie> getMoviesDetailsList(@RequestParam String name)
    {
        List<Movie> movies = chatClient.prompt()
                .user(u -> u.text("Give me top 5 movies of {name}").param("name", name))
                .call()
                .entity(new BeanOutputConverter<List<Movie>>(new ParameterizedTypeReference<List<Movie>>() {
                }));
        return movies;
    }

}
