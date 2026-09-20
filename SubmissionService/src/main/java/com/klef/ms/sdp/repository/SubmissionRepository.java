package com.klef.ms.sdp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.sdp.entity.Submission;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long>{
	 /**
     * Find all submissions by a specific student.
     */
    List<Submission> findByStudentId(Long studentId);

    /**
     * Find all submissions for a specific exam.
     */
    List<Submission> findByExamId(Long examId);

    /**
     * Check whether a submission already exists for a specific exam and student combination.
     */
    boolean existsByExamIdAndStudentId(Long examId, Long studentId);

    /**
     * Find submission by exam ID and student ID.
     */
    Optional<Submission> findByExamIdAndStudentId(Long examId, Long studentId);
	
	

}
