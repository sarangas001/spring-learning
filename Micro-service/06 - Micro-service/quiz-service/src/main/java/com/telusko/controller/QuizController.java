package com.telusko.controller;

import com.telusko.dto.QuestionsWrapper;
import com.telusko.dto.QuizDto;
import com.telusko.dto.Response;
import com.telusko.service.IQuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz")
public class QuizController {

    @Autowired
    private IQuizService service;

    @PostMapping("/create")
    public ResponseEntity<String> createQuiz(@RequestBody QuizDto quizDto)
    {
        return new ResponseEntity<>(service.createQuiz(quizDto.getCategoryName(),quizDto.getNumQuestions(),quizDto.getTitle()), HttpStatus.CREATED);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<List<QuestionsWrapper>> getQuizQuestions(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.getQuizQuestions(id), HttpStatus.OK);
    }


    @PostMapping("/submit/{id}")
    public ResponseEntity<Integer> submitQuiz(@PathVariable("id") Integer id, @RequestBody List<Response> response)
    {
        return new ResponseEntity<>(service.calculateResult(id, response), HttpStatus.OK);
    }

}
