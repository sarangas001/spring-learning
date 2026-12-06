package com.telusko.mapper;

import com.telusko.dto.QuestionsWrapper;
import com.telusko.entity.Question;
import org.springframework.stereotype.Component;

@Component
public class QuestionMapper {
    public QuestionsWrapper toWrapper(Question q) {
        return new QuestionsWrapper(
                q.getId(), q.getQuestionTitle(),
                q.getOption1(), q.getOption2(), q.getOption3(), q.getOption4());
    }
}