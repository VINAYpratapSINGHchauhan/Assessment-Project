package com.CampusFlow.CampusFlow.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.CampusFlow.CampusFlow.entity.Assignment;
import com.CampusFlow.CampusFlow.entity.Course;
import com.CampusFlow.CampusFlow.entity.Enrollment;
import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.entity.Submission;
import com.CampusFlow.CampusFlow.repository.AssignmentRepository;
import com.CampusFlow.CampusFlow.repository.CourseRepository;
import com.CampusFlow.CampusFlow.repository.EnrollmentRepository;
import com.CampusFlow.CampusFlow.repository.SubmissionRepository;
import com.CampusFlow.CampusFlow.security.AccessCheck;

import jakarta.transaction.Transactional;


@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AccessCheck accessCheck;
    private final SubmissionRepository submissionRepository;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            AccessCheck accessCheck,
            SubmissionRepository submissionRepository) {

        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.accessCheck = accessCheck;
        this.submissionRepository = submissionRepository;
    }

    public List<Assignment> getAllAssignments() {

        User user = accessCheck.currentUser();

        List<Course> courses;

        if (user.getRole().equals("FACULTY")) {

            courses = courseRepository.findByFaculty_Id(user.getId());

        } else {

            courses = enrollmentRepository
                    .findByStudent_IdAndStatus(user.getId(), "ACTIVE")
                    .stream()
                    .map(Enrollment::getCourse)
                    .toList();
        }

        return courses.stream()
                .flatMap(course -> assignmentRepository
                        .findByCourse_Id(course.getId()).stream())
                .toList();
    }

    public Assignment getAssignmentById(Integer id) {

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(()
                        -> new RuntimeException("Assignment not found"));

        accessCheck.checkCourse(assignment.getCourse());

        return assignment;
    }

    @Transactional
    public Assignment createAssignment(Assignment assignment) {

        if (assignment.getCourse().getId() == null) {
            throw new IllegalArgumentException("Course ID is required");
        }

        Course course = courseRepository
                .findById(assignment.getCourse().getId())
                .orElseThrow(()
                        -> new RuntimeException("Course not found"));

        accessCheck.checkFaculty(course);

        assignment.setId(null);
        assignment.setCourse(course);

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment updateAssignment(
            Integer id, Assignment assignment) {

        Assignment existing = getAssignmentById(id);

        accessCheck.checkFaculty(existing.getCourse());

        if (assignment.getCourse().getId() == null) {
            throw new IllegalArgumentException("Course ID is required");
        }

        Course course = courseRepository
                .findById(assignment.getCourse().getId())
                .orElseThrow(()
                        -> new RuntimeException("Course not found"));

        accessCheck.checkFaculty(course);

        List<Submission> submissions = submissionRepository.findByAssignment_Id(id);

        if (!existing.getCourse().getId().equals(course.getId()) && !submissions.isEmpty()) {
            throw new IllegalArgumentException("Cannot move assignment with submissions");
        }

        for (Submission submission : submissions) {
            if (submission.getMarks() != null && submission.getMarks().compareTo(assignment.getMaxMarks()) > 0) {
                throw new IllegalArgumentException("Maximum marks below existing evaluation");
            }
        }

        existing.setTitle(assignment.getTitle());
        existing.setDescription(assignment.getDescription());
        existing.setDueDate(assignment.getDueDate());
        existing.setMaxMarks(assignment.getMaxMarks());
        existing.setCourse(course);

        return assignmentRepository.save(existing);
    }

    @Transactional
    public void deleteAssignment(Integer id) {

        Assignment assignment = getAssignmentById(id);

        accessCheck.checkFaculty(assignment.getCourse());

        assignmentRepository.delete(assignment);
    }

    public List<Assignment> getCourseAssignments(Integer courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(()
                        -> new RuntimeException("Course not found"));

        accessCheck.checkCourse(course);

        return assignmentRepository.findByCourse_Id(courseId);
    }
}
