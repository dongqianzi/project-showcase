package com.example.homework.repository;

import com.example.homework.entity.Homework;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HomeworkRepository extends JpaRepository<Homework, Integer> {

    List<Homework> findByTeacherIdOrderByPublishTimeDesc(Integer teacherId);

    List<Homework> findAllByOrderByPublishTimeDesc();

    List<Homework> findByCourseIdOrderByPublishTimeDesc(Integer courseId);

    List<Homework> findByCourseIdIn(List<Integer> courseIds);
}