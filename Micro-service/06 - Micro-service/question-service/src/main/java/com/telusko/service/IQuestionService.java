package com.telusko.service;

import com.telusko.dto.QuestionsWrapper;
import com.telusko.dto.Response;
import com.telusko.entity.Question;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface IQuestionService {
    List<Question> getAllQuestions();
    List<Question> getAllQuestionsByCategory(String category);
    String addQuestion(Question question);
    Question updateQuestion(Question question);
    String deleteQuestion(Integer id);

    List<Integer> getQuestionsForQuiz(String categoryName, Integer numQuestions);

   List<QuestionsWrapper> getQuestionsFromId(List<Integer> questionIds);

    Integer getScore(List<Response> responses);
}
