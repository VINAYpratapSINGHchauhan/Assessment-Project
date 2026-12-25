package com.CampusFlow.CampusFlow.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.CampusFlow.CampusFlow.entity.Assignment;
import com.CampusFlow.CampusFlow.entity.Submission;
import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.repository.AssignmentRepository;
import com.CampusFlow.CampusFlow.repository.SubmissionRepository;
import com.CampusFlow.CampusFlow.security.AccessCheck;

import jakarta.transaction.Transactional;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final AccessCheck accessCheck;

    public SubmissionService(
            SubmissionRepository submissionRepository,
            AssignmentRepository assignmentRepository,
            AccessCheck accessCheck) {

        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.accessCheck = accessCheck;
    }

    @Transactional
    public Submission submitAssignment(Submission submission) {

        User student = accessCheck.currentUser();

        if (submission.getSubmissionText() == null || submission.getSubmissionText().isBlank()) {
            throw new IllegalArgumentException("Submission text or link is required");
        }

        if (submission.getAssignment().getId() == null) {
            throw new IllegalArgumentException("Assignment ID is required");
        }

        Assignment assignment = assignmentRepository
                .findById(submission.getAssignment().getId())
                .orElseThrow(() ->
                    new RuntimeException("Assignment not found"));

        accessCheck.checkCourse(assignment.getCourse());

        if (!LocalDateTime.now().isBefore(assignment.getDueDate())) {
            throw new IllegalArgumentException(
                    "Assignment deadline has passed");
        }

        Submission existing = submissionRepository
                .findByAssignment_IdAndStudent_Id(
                        assignment.getId(), student.getId())
                .orElse(null);

        if (existing != null) {

            existing.setSubmissionText(submission.getSubmissionText());
            existing.setSubmittedAt(LocalDateTime.now());

            return submissionRepository.save(existing);
        }

        submission.setId(null);
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setMarks(null);
        submission.setFeedback(null);

        return submissionRepository.save(submission);
    }

    public List<Submission> getAssignmentSubmissions(
            Integer assignmentId) {

        Assignment assignment = assignmentRepository
                .findById(assignmentId)
                .orElseThrow(() ->
                    new RuntimeException("Assignment not found"));

        accessCheck.checkFaculty(assignment.getCourse());

        return submissionRepository.findByAssignment_Id(assignmentId);
    }

    public List<Submission> getStudentSubmissions(Integer studentId) {

        accessCheck.checkStudent(studentId);

        return submissionRepository.findByStudent_Id(studentId);
    }

    public Submission getSubmissionById(Integer id) {

        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Submission not found"));

        User user = accessCheck.currentUser();

        if ("FACULTY".equals(user.getRole())) {

            accessCheck.checkFaculty(
                    submission.getAssignment().getCourse());

        } else {

            accessCheck.checkStudent(
                    submission.getStudent().getId());
        }

        return submission;
    }

    @Transactional
    public Submission evaluateSubmission(
            Integer id, Submission submission) {

        Submission existing = getSubmissionById(id);

        accessCheck.checkFaculty(
                existing.getAssignment().getCourse());

        if (submission.getMarks() == null ||
                submission.getMarks().signum() < 0 ||
                submission.getMarks().scale() > 2 ||
                submission.getMarks().compareTo(
                    existing.getAssignment().getMaxMarks()) > 0) {

            throw new IllegalArgumentException("Invalid marks");
        }

        existing.setMarks(submission.getMarks());
        existing.setFeedback(submission.getFeedback());

        return submissionRepository.save(existing);
    }
}