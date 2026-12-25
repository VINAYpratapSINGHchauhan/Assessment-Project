package com.CampusFlow.CampusFlow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Course Name is required")
    @Column(name = "courseName", nullable = false, length = 150)
    @Size(max = 150, message = "Must be at most 150 characters")
    private String courseName;

    @Column(name = "courseCode", unique = true, length = 30)
    @Size(max = 30, message = "Must be at most 30 characters")
    private String courseCode;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Integer credits;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer semester;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "faculty_id", nullable = false)
    private User faculty;

}
