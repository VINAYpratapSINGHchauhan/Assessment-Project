package com.CampusFlow.CampusFlow.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.CampusFlow.CampusFlow.entity.Department;
import com.CampusFlow.CampusFlow.repository.DepartmentRepository;

import jakarta.transaction.Transactional;



@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Integer id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    @Transactional
    public Department createDepartment(Department department) {
        department.setId(null);
        return departmentRepository.save(department);
    }

    @Transactional
    public Department updateDepartment(Integer id, Department department) {
        Department existing = getDepartmentById(id);
        existing.setName(department.getName());
        return departmentRepository.save(existing);
    }

    @Transactional
    public void deleteDepartment(Integer id) {
        Department department = getDepartmentById(id);
        departmentRepository.delete(department);
    }
}