package com.CampusFlow.CampusFlow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.CampusFlow.CampusFlow.entity.Announcement;


public interface AnnouncementRepository extends JpaRepository<Announcement, Integer> {

    List<Announcement> findByCourse_IdInOrCourseIsNull(List<Integer> courseIds);

}