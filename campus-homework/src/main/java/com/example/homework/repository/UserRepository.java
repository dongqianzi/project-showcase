package com.example.homework.repository;

import com.example.homework.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<UserAccount, Integer> {



    List<UserAccount> findByRoleOrderByIdAsc(String role);

    UserAccount findByStudentNo(String studentNo);

    UserAccount findByUsername(String username);

    List<UserAccount> findByImportBatch(String importBatch);

    List<UserAccount> findByRoleAndClassNameOrderByIdAsc(String role, String className);

    long countByRoleAndClassName(String role, String className);
}