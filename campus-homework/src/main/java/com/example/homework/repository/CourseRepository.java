package com.example.homework.repository;

import com.example.homework.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Integer> {

    List<Course> findByTeacherIdOrderByIdAsc(Integer teacherId);

    List<Course> findAllByOrderByIdAsc();

    List<Course> findByTeacherIdAndCourseNameContainingOrderByIdAsc(Integer teacherId, String courseName);
}