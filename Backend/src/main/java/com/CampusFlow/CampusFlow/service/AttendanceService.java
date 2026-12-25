package com.CampusFlow.CampusFlow.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.CampusFlow.CampusFlow.entity.Attendance;
import com.CampusFlow.CampusFlow.entity.Course;
import com.CampusFlow.CampusFlow.entity.Enrollment;
import com.CampusFlow.CampusFlow.repository.AttendanceRepository;
import com.CampusFlow.CampusFlow.repository.CourseRepository;
import com.CampusFlow.CampusFlow.repository.EnrollmentRepository;
import com.CampusFlow.CampusFlow.security.AccessCheck;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AccessCheck accessCheck;
    private final CourseRepository courseRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EnrollmentRepository enrollmentRepository, AccessCheck accessCheck, CourseRepository courseRepository) {
        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.accessCheck = accessCheck;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public List<Attendance> markAttendance(
            List<Attendance> attendanceList) {

        if (attendanceList.isEmpty()) {
            throw new IllegalArgumentException("Attendance records are required");
        }

        Integer courseId = null;

        for (Attendance attendance : attendanceList) {

            if (attendance == null || attendance.getEnrollment() == null ||
                    attendance.getEnrollment().getId() == null || attendance.getAttendanceDate() == null) {
                throw new IllegalArgumentException("Enrollment and attendance date are required");
            }

            Enrollment enrollment = enrollmentRepository
                    .findById(attendance.getEnrollment().getId())
                    .orElseThrow(()
                            -> new RuntimeException("Enrollment not found"));

            accessCheck.checkFaculty(enrollment.getCourse());

            if (!"ACTIVE".equals(enrollment.getStatus())) {
                throw new IllegalArgumentException("Only active enrollments can be marked");
            }

            Integer currentCourseId = enrollment.getCourse().getId();

            if (courseId == null) {
                courseId = currentCourseId;
            } else if (!courseId.equals(currentCourseId)) {
                throw new IllegalArgumentException(
                        "All enrollments must belong to the same course");
            }

            if (attendance.getStatus() == null ||
                    !List.of("PRESENT", "ABSENT", "LATE").contains(attendance.getStatus())) {

                throw new IllegalArgumentException(
                        "Invalid attendance status");
            }

            attendance.setId(null);
            attendance.setEnrollment(enrollment);
        }

        return attendanceRepository.saveAll(attendanceList);
    }

    public List<Attendance> getCourseAttendance(Integer courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(()
                        -> new RuntimeException("Course not found"));

        accessCheck.checkFaculty(course);

        return attendanceRepository.findByEnrollment_Course_Id(courseId);
    }

    public List<Attendance> getStudentAttendance(Integer studentId) {

        accessCheck.checkStudent(studentId);

        return attendanceRepository.findByEnrollment_Student_Id(studentId);
    }

    public Map<String, Long> getAttendanceSummary(Integer studentId) {

        List<Attendance> records = getStudentAttendance(studentId);

        long present = records.stream()
                .filter(a -> a.getStatus().equalsIgnoreCase("PRESENT"))
                .count();

        long absent = records.stream()
                .filter(a -> a.getStatus().equalsIgnoreCase("ABSENT"))
                .count();

        Map<String, Long> summary = new HashMap<>();
        summary.put("present", present);
        summary.put("absent", absent);
        summary.put("total", (long) records.size());

        return summary;
    }
}
