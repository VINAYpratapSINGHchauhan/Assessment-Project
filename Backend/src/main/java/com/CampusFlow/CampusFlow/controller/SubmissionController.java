package com.CampusFlow.CampusFlow.controller;
import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.CampusFlow.CampusFlow.entity.Submission;
import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.service.SubmissionService;
import com.CampusFlow.CampusFlow.service.UserService;

import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final UserService userService;

    public SubmissionController(
            SubmissionService submissionService,
            UserService userService) {
        this.submissionService = submissionService;
        this.userService = userService;
    }

    @PostMapping
    public Submission submitAssignment(@Valid  @RequestBody Submission submission) {
        return submissionService.submitAssignment(submission);
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<Submission> getAssignmentSubmissions(
            @PathVariable Integer assignmentId) {
        return submissionService.getAssignmentSubmissions(assignmentId);
    }

    @GetMapping("/my-submissions")
    public List<Submission> getMySubmissions(Principal principal) {
        User user = userService.getUserByEmail(principal.getName());
        return submissionService.getStudentSubmissions(user.getId());
    }

    @GetMapping("/{id}")
    public Submission getSubmissionById(@PathVariable Integer id) {
        return submissionService.getSubmissionById(id);
    }

    @PatchMapping("/{id}/evaluate")
    public Submission evaluateSubmission(
            @PathVariable Integer id,
             @RequestBody Submission submission) {
        return submissionService.evaluateSubmission(id, submission);
    }
}