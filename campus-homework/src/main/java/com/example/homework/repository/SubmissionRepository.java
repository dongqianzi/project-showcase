package com.example.homework.repository;

import com.example.homework.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Integer> {

    Submission findByHomeworkIdAndStudentId(Integer homeworkId, Integer studentId);

    List<Submission> findByHomeworkId(Integer homeworkId);

    List<Submission> findByHomeworkIdIn(List<Integer> homeworkIds);

    long countByHomeworkId(Integer homeworkId);

    List<Submission> findByStudentId(Integer studentId);

    List<Submission> findByStudentIdIn(List<Integer> studentIds);
}