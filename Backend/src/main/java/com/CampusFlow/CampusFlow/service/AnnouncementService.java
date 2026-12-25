package com.CampusFlow.CampusFlow.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.CampusFlow.CampusFlow.entity.Announcement;
import com.CampusFlow.CampusFlow.entity.Course;
import com.CampusFlow.CampusFlow.entity.User;
import com.CampusFlow.CampusFlow.repository.AnnouncementRepository;
import com.CampusFlow.CampusFlow.repository.CourseRepository;
import com.CampusFlow.CampusFlow.repository.EnrollmentRepository;
import com.CampusFlow.CampusFlow.security.AccessCheck;

import jakarta.transaction.Transactional;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AccessCheck accessCheck;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            AccessCheck accessCheck) {

        this.announcementRepository = announcementRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.accessCheck = accessCheck;
    }

    public List<Announcement> getAllAnnouncements() {

        User user = accessCheck.currentUser();

        List<Integer> courseIds;

        if ("FACULTY".equals(user.getRole())) {

            courseIds = courseRepository.findByFaculty_Id(user.getId())
                    .stream()
                    .map(Course::getId)
                    .toList();

        } else {

            courseIds = enrollmentRepository
                    .findByStudent_IdAndStatus(user.getId(), "ACTIVE")
                    .stream()
                    .map(e -> e.getCourse().getId())
                    .toList();
        }

        return announcementRepository
                .findByCourse_IdInOrCourseIsNull(courseIds);
    }

    public Announcement getAnnouncementById(Integer id) {

        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(()
                        -> new RuntimeException("Announcement not found"));

        if (announcement.getCourse() != null) {
            accessCheck.checkCourse(announcement.getCourse());
        }

        return announcement;
    }

    @Transactional
    public Announcement createAnnouncement(Announcement announcement) {

        announcement.setId(null);
        announcement.setCreatedBy(accessCheck.currentUser());

        if (announcement.getCourse() != null) {

            if (announcement.getCourse().getId() == null) {
                throw new IllegalArgumentException("Course ID is required");
            }

            Course course = courseRepository
                    .findById(announcement.getCourse().getId())
                    .orElseThrow(()
                            -> new RuntimeException("Course not found"));

            accessCheck.checkFaculty(course);

            announcement.setCourse(course);
        }

        return announcementRepository.save(announcement);
    }

    @Transactional
    public Announcement updateAnnouncement(
            Integer id, Announcement announcement) {

        Announcement existing = getAnnouncementById(id);

        checkOwner(existing);

        if (announcement.getCourse() != null) {

            if (announcement.getCourse().getId() == null) {
                throw new IllegalArgumentException("Course ID is required");
            }

            Course course = courseRepository
                    .findById(announcement.getCourse().getId())
                    .orElseThrow(()
                            -> new RuntimeException("Course not found"));

            accessCheck.checkFaculty(course);

            existing.setCourse(course);

        } else {
            existing.setCourse(null);
        }

        existing.setTitle(announcement.getTitle());
        existing.setMessage(announcement.getMessage());

        return announcementRepository.save(existing);
    }

    @Transactional
    public void deleteAnnouncement(Integer id) {

        Announcement announcement = getAnnouncementById(id);

        checkOwner(announcement);

        announcementRepository.delete(announcement);
    }

    private void checkOwner(Announcement announcement) {

        if (!announcement.getCreatedBy().getId()
                .equals(accessCheck.currentUser().getId())) {

            throw new AccessDeniedException("Access denied");
        }
    }
}
