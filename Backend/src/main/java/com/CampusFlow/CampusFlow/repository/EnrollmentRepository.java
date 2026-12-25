package com.CampusFlow.CampusFlow.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.CampusFlow.CampusFlow.entity.Enrollment;


public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

    List<Enrollment> findByStudent_Id(Integer studentId);

    boolean existsByStudent_IdAndCourse_Id(Integer studentId, Integer courseId);

    List<Enrollment> findByStudent_IdAndStatus(Integer studentId, String status);

    boolean existsByStudent_IdAndCourse_IdAndStatus(Integer studentId, Integer courseId, String status);

    List<Enrollment> findByCourse_Faculty_IdAndStatus(Integer facultyId, String status);

    boolean existsByStudent_Id(Integer studentId);
    long countByCourse_Faculty_Id(Integer facultyId);

}