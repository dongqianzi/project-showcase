package com.example.homework.controller;

import com.example.homework.entity.UserAccount;
import com.example.homework.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class DemoPasswords implements CommandLineRunner {
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    private final UserRepository users;

    public DemoPasswords(UserRepository users) { this.users = users; }

    static String hash(String value) { return ENCODER.encode(value); }
    static boolean matches(String value, String encoded) {
        return encoded != null && ENCODER.matches(value, encoded);
    }
    private static String required(String key) {
        String value = System.getenv(key);
        if (value == null || value.trim().length() < 12)
            throw new IllegalStateException("Set a demo password of at least 12 characters in " + key);
        return value;
    }
    static String initialStudentHash() { return hash(required("DEMO_STUDENT_PASSWORD")); }

    @Override
    public void run(String... args) {
        String studentPassword = required("DEMO_STUDENT_PASSWORD");
        if (users.findByUsername("demo_teacher") != null) return;
        String teacherPassword = required("DEMO_TEACHER_PASSWORD");
        if (studentPassword.equals(teacherPassword))
            throw new IllegalStateException("Use different demo passwords");
        UserAccount teacher = new UserAccount();
        teacher.setUsername("demo_teacher");
        teacher.setRealName("Demo Teacher");
        teacher.setPassword(hash(teacherPassword));
        teacher.setRole("TEACHER");
        teacher.setPasswordChanged(true);
        teacher.setCreateTime(LocalDateTime.now());
        users.save(teacher);
    }
}
