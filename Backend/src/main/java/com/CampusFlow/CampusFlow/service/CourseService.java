package com.CampusFlow.CampusFlow.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.CampusFlow.CampusFlow.entity.Course;
import com.CampusFlow.CampusFlow.entity.Enrollment;
import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.repository.DepartmentRepository;
import com.CampusFlow.CampusFlow.repository.UserRepository;
import com.CampusFlow.CampusFlow.repository.CourseRepository;
import com.CampusFlow.CampusFlow.repository.EnrollmentRepository;

import jakarta.transaction.Transactional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public CourseService(
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            DepartmentRepository departmentRepository,
            UserRepository userRepository) {

        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Integer id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
    }

    @Transactional
    public Course createCourse(Course course) {
        course.setId(null);
        validateCourse(course);
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Integer id, Course course) {
        Course existing = getCourseById(id);
        validateCourse(course);

        existing.setCourseName(course.getCourseName());
        existing.setCourseCode(course.getCourseCode());
        existing.setDescription(course.getDescription());
        existing.setCredits(course.getCredits());
        existing.setSemester(course.getSemester());
        existing.setDepartment(course.getDepartment());
        existing.setFaculty(course.getFaculty());

        return courseRepository.save(existing);
    }

    private void validateCourse(Course course) {

        if (course.getDepartment() == null || course.getDepartment().getId() == null ||
                course.getFaculty() == null || course.getFaculty().getId() == null) {
            throw new IllegalArgumentException("Department and faculty are required");
        }

        course.setDepartment(departmentRepository.findById(course.getDepartment().getId())
                .orElseThrow(() -> new RuntimeException("Department not found")));

        User faculty = userRepository.findById(course.getFaculty().getId())
                .orElseThrow(() -> new RuntimeException("Faculty not found"));

        if (!"FACULTY".equals(faculty.getRole())) {
            throw new IllegalArgumentException("Assigned user must be faculty");
        }

        course.setFaculty(faculty);
        if (course.getCourseCode() != null && course.getCourseCode().isBlank()) {
            course.setCourseCode(null);
        }

        if (course.getCredits() != null && course.getCredits() < 0) {
            throw new IllegalArgumentException("Credits cannot be negative");
        }
    }

    @Transactional
    public void deleteCourse(Integer id) {
        Course course = getCourseById(id);
        courseRepository.delete(course);
    }

    public List<Course> getFacultyCourses(Integer facultyId) {
        return courseRepository.findByFaculty_Id(facultyId);
    }

    public List<Course> getStudentCourses(Integer studentId) {

        return enrollmentRepository.findByStudent_IdAndStatus(studentId, "ACTIVE")
                .stream()
                .map(Enrollment::getCourse)
                .toList();
    }
}
