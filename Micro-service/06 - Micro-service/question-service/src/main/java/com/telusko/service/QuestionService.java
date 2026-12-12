package com.telusko.service;

import com.telusko.dto.QuestionsWrapper;
import com.telusko.dto.Response;
import com.telusko.entity.Question;
import com.telusko.mapper.QuestionMapper;
import com.telusko.repo.IQuestionRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class QuestionService implements IQuestionService{

    private IQuestionRepo repo;
    private QuestionMapper mapper;

    public QuestionService(IQuestionRepo repo, QuestionMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public List<Question> getAllQuestions() {
        List<Question> list = repo.findAll();
        return list;
    }

    @Override
    public List<Question> getAllQuestionsByCategory(String category) {
        return repo.findByCategory(category);
    }

    @Override
    public String addQuestion(Question question) {
        repo.save(question);
        return "Success";
    }

    @Override
    public Question updateQuestion(Question question) {
        return repo.save(question);
    }

    @Override
    public String deleteQuestion(Integer id) {
        repo.deleteById(id);
        return "Successfully deleted";
    }

    @Override
    public List<Integer> getQuestionsForQuiz(String categoryName, Integer numQuestions) {
        List<Integer> list = repo.findRandomQuestionsByCategory(categoryName, numQuestions);
        return list;
    }

    @Override
    public List<QuestionsWrapper> getQuestionsFromId(List<Integer> questionIds) {
        List<Question> list = repo.findAllById(questionIds);

        return list.stream().map(mapper::toWrapper).toList();
    }

    @Override
    public Integer getScore(List<Response> responses) {


        List<Integer> listOfIds = responses.stream().map(Response::getId).toList();

        Map<Integer, String> answerMap = repo.findAllById(listOfIds).stream().filter(question -> question.getId() != null && question.getRightAnswer() != null)
                .collect(Collectors.toMap(
                        Question::getId,
                        Question::getRightAnswer,
                        (existing, replacement) -> existing
                ));

        long matchingCount = responses.stream()
                .filter(response -> response.getResponse().equals(answerMap.get(response.getId())))
                .count();

        return (int) matchingCount;
    }
}
