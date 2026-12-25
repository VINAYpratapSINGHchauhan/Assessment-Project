package com.CampusFlow.CampusFlow.controller;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.CampusFlow.CampusFlow.entity.Attendance;
import com.CampusFlow.CampusFlow.service.AttendanceService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping
    public List<Attendance> markAttendance(
            @RequestBody List<@Valid Attendance> attendanceList) {
        return attendanceService.markAttendance(attendanceList);
    }

    @GetMapping("/course/{courseId}")
    public List<Attendance> getCourseAttendance(
            @PathVariable Integer courseId) {
        return attendanceService.getCourseAttendance(courseId);
    }

    @GetMapping("/student/{studentId}")
    public List<Attendance> getStudentAttendance(
            @PathVariable Integer studentId) {
        return attendanceService.getStudentAttendance(studentId);
    }

    @GetMapping("/summary/{studentId}")
    public Map<String, Long> getAttendanceSummary(
            @PathVariable Integer studentId) {
        return attendanceService.getAttendanceSummary(studentId);
    }
}