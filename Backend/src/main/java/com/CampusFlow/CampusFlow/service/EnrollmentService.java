package com.CampusFlow.CampusFlow.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.CampusFlow.CampusFlow.entity.Course;
import com.CampusFlow.CampusFlow.entity.Enrollment;
import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.repository.CourseRepository;
import com.CampusFlow.CampusFlow.repository.EnrollmentRepository;
import com.CampusFlow.CampusFlow.repository.UserRepository;
import com.CampusFlow.CampusFlow.security.AccessCheck;

import jakarta.transaction.Transactional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final AccessCheck accessCheck;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,UserRepository userRepository,AccessCheck accessCheck,CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository=userRepository;
        this.accessCheck=accessCheck;
        this.courseRepository=courseRepository;
    }

    public List<Enrollment> getAllEnrollments() {
        User user = accessCheck.currentUser();

        if ("FACULTY".equals(user.getRole())) {
            return enrollmentRepository.findByCourse_Faculty_IdAndStatus(user.getId(), "ACTIVE");
        }

        return enrollmentRepository.findAll();
    }

    public Enrollment getEnrollmentById(Integer id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }

    @Transactional
    public Enrollment createEnrollment(Enrollment enrollment) {

        Integer studentId = enrollment.getStudent().getId();
        Integer courseId = enrollment.getCourse().getId();

        if (studentId == null || courseId == null) {
            throw new IllegalArgumentException("Student and course IDs are required");
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(()
                        -> new RuntimeException("Student not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(()
                        -> new RuntimeException("Course not found"));

        if (!"STUDENT".equals(student.getRole())) {
            throw new IllegalArgumentException("User is not a student");
        }

        if (enrollmentRepository
                .existsByStudent_IdAndCourse_Id(studentId, courseId)) {

            throw new IllegalArgumentException(
                    "Student is already enrolled in this course");
        }

        if (!List.of("ACTIVE", "DROPPED").contains(enrollment.getStatus())) {
            throw new IllegalArgumentException("Invalid enrollment status");
        }

        enrollment.setId(null);
        enrollment.setStudent(student);
        enrollment.setCourse(course);

        return enrollmentRepository.save(enrollment);
    }

    public List<Enrollment> getStudentEnrollments(Integer studentId) {

        accessCheck.checkStudent(studentId);

        return enrollmentRepository.findByStudent_Id(studentId);
    }

    @Transactional
    public void deleteEnrollment(Integer id) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollmentRepository.delete(enrollment);
    }
}
