package com.telusko.service;

import com.telusko.dto.QuestionsWrapper;
import com.telusko.dto.Response;

import java.util.List;

public interface IQuizService {
    String createQuiz(String category, int numQ, String title);
    List<QuestionsWrapper> getQuizQuestions(Integer id);
    Integer calculateResult(Integer id, List<Response> response);
}
