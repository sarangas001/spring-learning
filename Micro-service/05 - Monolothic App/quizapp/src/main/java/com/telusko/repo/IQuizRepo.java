package com.telusko.repo;

import com.telusko.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IQuizRepo extends JpaRepository<Quiz, Integer> {
}
