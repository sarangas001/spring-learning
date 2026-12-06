package com.telusko.service;

import com.telusko.entity.Question;
import com.telusko.repo.IQuestionRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService implements IQuestionService{

    private IQuestionRepo repo;

    public QuestionService(IQuestionRepo repo) {
        this.repo = repo;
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
}
