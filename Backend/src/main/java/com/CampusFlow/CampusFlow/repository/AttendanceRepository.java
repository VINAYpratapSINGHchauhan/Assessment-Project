package com.CampusFlow.CampusFlow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.CampusFlow.CampusFlow.entity.Attendance;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {

    List<Attendance> findByEnrollment_Course_Id(Integer courseId);

    List<Attendance> findByEnrollment_Student_Id(Integer studentId);

    long countByEnrollment_Student_Id(Integer studentId);

    long countByEnrollment_Student_IdAndStatus(
            Integer studentId, String status);
}
