package com.CampusFlow.CampusFlow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.CampusFlow.CampusFlow.entity.Course;


public interface CourseRepository extends JpaRepository<Course, Integer> {

    List<Course> findByFaculty_Id(Integer facultyId);

    boolean existsByFaculty_Id(Integer facultyId);

}