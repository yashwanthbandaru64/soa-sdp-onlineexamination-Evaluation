package com.klef.soa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.soa.entity.Exam;
import com.klef.soa.entity.ExamStatus;

/**
 * Spring Data JPA Repository interface for Exam entities.
 */
@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByStatus(ExamStatus status);

    boolean existsByExamIdAndStatus(Long examId, ExamStatus status);
}
