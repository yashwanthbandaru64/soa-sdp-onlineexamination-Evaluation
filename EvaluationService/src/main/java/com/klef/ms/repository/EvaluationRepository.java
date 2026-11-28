package com.klef.ms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.entity.Evaluation;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    boolean existsBySubmissionId(Long submissionId);

    Optional<Evaluation> findBySubmissionId(Long submissionId);

    List<Evaluation> findByStudentId(Long studentId);

    List<Evaluation> findByExamId(Long examId);
}
