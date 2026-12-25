package com.CampusFlow.CampusFlow.security;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.CampusFlow.CampusFlow.entity.Course;
import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.repository.EnrollmentRepository;
import com.CampusFlow.CampusFlow.service.UserService;


@Component
public class AccessCheck {

    private final UserService userService;
    private final EnrollmentRepository enrollmentRepository;

    public AccessCheck(
            UserService userService,
            EnrollmentRepository enrollmentRepository) {

        this.userService = userService;
        this.enrollmentRepository = enrollmentRepository;
    }

    public User currentUser() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userService.getUserByEmail(email);
    }

    public void checkStudent(Integer studentId) {

        User user = currentUser();

        if (!"ADMIN".equals(user.getRole()) &&
                !("STUDENT".equals(user.getRole()) &&
                  user.getId().equals(studentId))) {

            throw new AccessDeniedException("Access denied");
        }
    }

    public void checkFaculty(Course course) {

        User user = currentUser();

        if (!"FACULTY".equals(user.getRole()) ||
                course.getFaculty() == null ||
                !course.getFaculty().getId().equals(user.getId())) {

            throw new AccessDeniedException("Access denied");
        }
    }

    public void checkCourse(Course course) {

        User user = currentUser();

        if ("FACULTY".equals(user.getRole())) {

            checkFaculty(course);

        } else if ("STUDENT".equals(user.getRole())) {

            if (!enrollmentRepository
                    .existsByStudent_IdAndCourse_IdAndStatus(
                            user.getId(), course.getId(), "ACTIVE")) {

                throw new AccessDeniedException("Access denied");
            }

        } else {
            throw new AccessDeniedException("Access denied");
        }
    }
}