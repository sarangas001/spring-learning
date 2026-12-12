package com.telusko.controller;

import com.telusko.dto.QuestionsWrapper;
import com.telusko.dto.Response;
import com.telusko.entity.Question;
import com.telusko.service.IQuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/question")
public class QuestionController {

    private IQuestionService service;

    public QuestionController(IQuestionService service) {
        this.service = service;
    }

    @GetMapping("/allQuestions")
    public ResponseEntity<List<Question>> getAllQuestions()
    {
        return new ResponseEntity<>(service.getAllQuestions(), HttpStatus.OK);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Question>> getQuestionByCategory(@PathVariable("category") String category)
    {
        return new ResponseEntity<List<Question>>(service.getAllQuestionsByCategory(category), HttpStatus.OK);
    }

    @PostMapping("/add")
    public ResponseEntity<String> addQuestion(@RequestBody Question question)
    {
        return new ResponseEntity<>(service.addQuestion(question), HttpStatus.CREATED);
    }

    @PutMapping("/update")
    public ResponseEntity<Question> updateQuestion(@RequestBody Question question)
    {
        return new ResponseEntity<>(service.updateQuestion(question), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteQuestion(@PathVariable("id") Integer id)
    {
        return new ResponseEntity<>(service.deleteQuestion(id), HttpStatus.ACCEPTED);
    }

    // generate
    @GetMapping("/generate")
    public ResponseEntity<List<Integer>> getQuestionForQuiz(@RequestParam String categoryName, @RequestParam Integer numQuestions)
    {
        return new ResponseEntity<>(service.getQuestionsForQuiz(categoryName, numQuestions), HttpStatus.OK);
    }

    // getQuestions (questionId)
    @PostMapping("/getQuestions")
    public ResponseEntity<List<QuestionsWrapper>> getQuestionsFromId(@RequestBody List<Integer> questionIds)
    {
        return new ResponseEntity<>(service.getQuestionsFromId(questionIds), HttpStatus.OK);
    }


    // get Score
    @PostMapping("/getScore")
    public ResponseEntity<Integer> getScore(@RequestBody List<Response> responses)
    {
        return new ResponseEntity<>(service.getScore(responses), HttpStatus.OK);
    }
}
