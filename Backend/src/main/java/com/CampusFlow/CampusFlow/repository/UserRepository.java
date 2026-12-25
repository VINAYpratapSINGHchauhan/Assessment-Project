package com.CampusFlow.CampusFlow.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.CampusFlow.CampusFlow.entity.User;


public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);
    long countByRole(String role);

}