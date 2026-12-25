package com.CampusFlow.CampusFlow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.CampusFlow.CampusFlow.entity.Submission;

public interface SubmissionRepository extends JpaRepository<Submission, Integer> {

    List<Submission> findByAssignment_Id(Integer assignmentId);

    List<Submission> findByStudent_Id(Integer studentId);

    boolean existsByAssignment_IdAndStudent_Id(Integer assignmentId, Integer studentId);

    Optional<Submission> findByAssignment_IdAndStudent_Id(
            Integer assignmentId, Integer studentId);

    long countByAssignment_Course_Faculty_Id(Integer facultyId);

    long countByAssignment_Course_Faculty_IdAndMarksIsNull(
            Integer facultyId);

    long countByStudent_Id(Integer studentId);

    long countByStudent_IdAndMarksIsNotNull(Integer studentId);
}
