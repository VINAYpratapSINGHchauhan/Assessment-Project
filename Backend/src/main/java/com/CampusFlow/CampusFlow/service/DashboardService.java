package com.CampusFlow.CampusFlow.service;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.CampusFlow.CampusFlow.repository.AssignmentRepository;
import com.CampusFlow.CampusFlow.repository.AttendanceRepository;
import com.CampusFlow.CampusFlow.repository.CourseRepository;
import com.CampusFlow.CampusFlow.repository.DepartmentRepository;
import com.CampusFlow.CampusFlow.repository.EnrollmentRepository;
import com.CampusFlow.CampusFlow.repository.SubmissionRepository;
import com.CampusFlow.CampusFlow.repository.UserRepository;
import com.CampusFlow.CampusFlow.security.AccessCheck;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final AttendanceRepository attendanceRepository;
    private final AccessCheck accessCheck;

    public DashboardService(
            UserRepository userRepository,
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            AssignmentRepository assignmentRepository,
            SubmissionRepository submissionRepository,
            AttendanceRepository attendanceRepository,
            AccessCheck accessCheck) {

        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.attendanceRepository = attendanceRepository;
        this.accessCheck = accessCheck;
    }

    public Map<String, Object> getAdminDashboard() {

        return Map.of(
            "totalUsers", userRepository.count(),
            "totalStudents", userRepository.countByRole("STUDENT"),
            "totalFaculty", userRepository.countByRole("FACULTY"),
            "totalDepartments", departmentRepository.count(),
            "totalCourses", courseRepository.count(),
            "totalEnrollments", enrollmentRepository.count()
        );
    }

    public Map<String, Object> getFacultyDashboard() {

        Integer facultyId = accessCheck.currentUser().getId();

        return Map.of(
            "totalCourses",
                courseRepository.findByFaculty_Id(facultyId).size(),

            "totalEnrollments",
                enrollmentRepository
                    .countByCourse_Faculty_Id(facultyId),

            "totalAssignments",
                assignmentRepository
                    .countByCourse_Faculty_Id(facultyId),

            "totalSubmissions",
                submissionRepository
                    .countByAssignment_Course_Faculty_Id(facultyId),

            "pendingEvaluations",
                submissionRepository
                    .countByAssignment_Course_Faculty_IdAndMarksIsNull(
                        facultyId)
        );
    }

    public Map<String, Object> getStudentDashboard() {

        Integer studentId = accessCheck.currentUser().getId();

        List<Integer> courseIds = enrollmentRepository
                .findByStudent_IdAndStatus(studentId, "ACTIVE")
                .stream()
                .map(e -> e.getCourse().getId())
                .toList();

        long total = attendanceRepository
                .countByEnrollment_Student_Id(studentId);

        long present = attendanceRepository
                .countByEnrollment_Student_IdAndStatus(
                        studentId, "PRESENT");

        double percentage = total == 0
                ? 0
                : Math.round(present * 10000.0 / total) / 100.0;

        return Map.of(
            "totalCourses", courseIds.size(),

            "totalAssignments", courseIds.isEmpty() ? 0 :
                assignmentRepository.countByCourse_IdIn(courseIds),

            "totalSubmissions",
                submissionRepository.countByStudent_Id(studentId),

            "evaluatedSubmissions",
                submissionRepository
                    .countByStudent_IdAndMarksIsNotNull(studentId),

            "attendancePercentage", percentage
        );
    }
}