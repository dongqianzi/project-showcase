package com.example.homework.service;

import com.example.homework.entity.ServerLog;
import com.example.homework.entity.UserAccount;
import com.example.homework.repository.ServerLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class LogService {

    private final ServerLogRepository serverLogRepository;

    public LogService(ServerLogRepository serverLogRepository) {
        this.serverLogRepository = serverLogRepository;
    }

    public void record(UserAccount user, String operation, String detail) {
        ServerLog log = new ServerLog();

        if (user != null) {
            log.setUserId(user.getId());
            log.setUsername(user.getUsername());
        } else {
            log.setUserId(null);
            log.setUsername("UNKNOWN");
        }

        log.setOperation(operation);
        log.setDetail(detail);
        log.setCreateTime(LocalDateTime.now());

        serverLogRepository.save(log);

        System.out.println("[系统日志] " + operation + " - " + detail);
    }
}
