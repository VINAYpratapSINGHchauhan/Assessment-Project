package com.CampusFlow.CampusFlow.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.repository.UserRepository;
import com.CampusFlow.CampusFlow.repository.CourseRepository;
import com.CampusFlow.CampusFlow.repository.EnrollmentRepository;
import com.CampusFlow.CampusFlow.repository.SubmissionRepository;
import com.CampusFlow.CampusFlow.repository.DepartmentRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubmissionRepository submissionRepository;
    private final DepartmentRepository departmentRepository;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            SubmissionRepository submissionRepository,
            DepartmentRepository departmentRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.departmentRepository = departmentRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));
    }

    @Transactional
    public User createUser(User user) {

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        validateRole(user.getRole());

        user.setId(null);
        if (user.getActive() == null) {
            user.setActive(true);
        }
        resolveDepartment(user);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Integer id, User user) {

        User existing = getUserById(id);

        validateRole(user.getRole());

        if (!existing.getRole().equals(user.getRole()) &&
                (courseRepository.existsByFaculty_Id(id) ||
                 enrollmentRepository.existsByStudent_Id(id) ||
                 submissionRepository.countByStudent_Id(id) > 0)) {
            throw new IllegalArgumentException("Cannot change role while academic records depend on user");
        }

        resolveDepartment(user);
        existing.setName(user.getName());
        existing.setEmail(user.getEmail());
        existing.setRole(user.getRole());
        existing.setDepartment(user.getDepartment());

        if (user.getPassword() != null &&
                !user.getPassword().isBlank()) {

            existing.setPassword(
                    passwordEncoder.encode(user.getPassword()));
        }

        return userRepository.save(existing);
    }

    public User updateStatus(Integer id, Boolean active) {

        if (active == null) {
            throw new IllegalArgumentException("Active status is required");
        }

        User user = getUserById(id);
        user.setActive(active);

        return userRepository.save(user);
    }

    private void resolveDepartment(User user) {

        if (user.getDepartment() != null) {
            if (user.getDepartment().getId() == null) {
                throw new IllegalArgumentException("Department ID is required");
            }
            user.setDepartment(departmentRepository.findById(user.getDepartment().getId())
                    .orElseThrow(() -> new RuntimeException("Department not found")));
        }
    }

    private void validateRole(String role) {

        if (!List.of("ADMIN", "FACULTY", "STUDENT").contains(role)) {
            throw new IllegalArgumentException("Invalid role");
        }
    }
}