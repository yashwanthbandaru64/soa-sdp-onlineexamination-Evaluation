package com.klef.soa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.soa.entity.Question;

/**
 * Spring Data JPA Repository interface for Question entities.
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByExamExamId(Long examId);

    List<Question> findByExamExamIdOrderByQuestionIdAsc(Long examId);
}
