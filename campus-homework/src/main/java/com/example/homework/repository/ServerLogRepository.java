package com.example.homework.repository;

import com.example.homework.entity.ServerLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServerLogRepository extends JpaRepository<ServerLog, Integer> {

    List<ServerLog> findAllByOrderByCreateTimeDesc();
}