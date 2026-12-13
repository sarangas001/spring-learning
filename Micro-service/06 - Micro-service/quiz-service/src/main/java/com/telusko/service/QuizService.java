package com.telusko.service;

import com.telusko.dto.QuestionsWrapper;
import com.telusko.dto.Response;
import com.telusko.entity.Quiz;
import com.telusko.feign.QuizInterface;
import com.telusko.repo.IQuizRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class QuizService implements IQuizService {
    @Autowired
    private IQuizRepo repo;

    @Autowired
    private QuizInterface quizInterface;

    @Override
    public String createQuiz(String category, int numQ, String title) {

        List<Integer> questions = quizInterface.getQuestionForQuiz(category, numQ).getBody();
        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestionIds(questions);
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

        List<Integer> questionIds = quiz.getQuestionIds();

         return quizInterface.getQuestionsFromId(questionIds).getBody();

    }

    @Override
    public Integer calculateResult(Integer id, List<Response> response) {
        Quiz quiz = repo.findById(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Quiz not found: " + id
        ));

//        List<Question> questions = quiz.getQuztions();
        int right = 0;
//        int i = 0;
//        for (Response response1 : response)
//        {
//            if (response1.getResponse().equals(questions.get(i).getRightAnswer()))
//                right++;
//
//            i ++;
//        }

        return right;
    }
}
