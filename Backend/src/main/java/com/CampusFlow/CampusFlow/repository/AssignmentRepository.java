package com.CampusFlow.CampusFlow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.CampusFlow.CampusFlow.entity.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Integer> {

    List<Assignment> findByCourse_Id(Integer courseId);

    long countByCourse_Faculty_Id(Integer facultyId);

    long countByCourse_IdIn(List<Integer> courseIds);

}
