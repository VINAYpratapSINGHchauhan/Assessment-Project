package com.CampusFlow.CampusFlow.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.CampusFlow.CampusFlow.entity.Department;


public interface DepartmentRepository extends JpaRepository<Department, Integer> {

}