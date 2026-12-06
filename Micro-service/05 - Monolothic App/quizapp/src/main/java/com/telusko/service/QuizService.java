package com.telusko.service;

import com.telusko.dto.QuestionsWrapper;
import com.telusko.dto.Response;
import com.telusko.entity.Question;
import com.telusko.entity.Quiz;
import com.telusko.mapper.QuestionMapper;
import com.telusko.repo.IQuestionRepo;
import com.telusko.repo.IQuizRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService implements IQuizService {
    @Autowired
    private IQuizRepo repo;

    @Autowired
    private IQuestionRepo questionRepo;

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public String createQuiz(String category, int numQ, String title) {
        List<Question> list = questionRepo.findRandomQuestionsByCategory(category, numQ);
        Quiz quiz = new Quiz();
        quiz.setQuztions(list);
        quiz.setTitle(title);
        repo.save(quiz);
        return "Success";
    }

    @Override
    public List<QuestionsWrapper> getQuizQuestions(Integer id) {
        Quiz quiz = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Quiz not found: " + id
                ));
        return quiz.getQuztions().stream().map(questionMapper::toWrapper)
                .toList();
    }

    @Override
    public Integer calculateResult(Integer id, List<Response> response) {
        Quiz quiz = repo.findById(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Quiz not found: " + id
        ));

        List<Question> questions = quiz.getQuztions();
        int right = 0;
        int i = 0;
        for (Response response1 : response)
        {
            if (response1.getResponse().equals(questions.get(i).getRightAnswer()))
                right++;

            i ++;
        }

        return right;
    }
}
