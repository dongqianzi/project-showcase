package com.example.homework.controller;

import com.example.homework.entity.Submission;
import com.example.homework.entity.UserAccount;
import com.example.homework.repository.SubmissionRepository;
import com.example.homework.repository.UserRepository;
import com.example.homework.service.LogService;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
public class StudentManageController {

    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final LogService logService;

    public StudentManageController(UserRepository userRepository,
            SubmissionRepository submissionRepository,
            LogService logService) {
        this.userRepository = userRepository;
        this.submissionRepository = submissionRepository;
        this.logService = logService;
    }

    @GetMapping("/teacher/students")
    public String studentManagePage(HttpSession session, Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        List<UserAccount> studentList = userRepository.findByRoleOrderByIdAsc("STUDENT");

        String latestImportBatch = findLatestImportBatch(studentList);

        model.addAttribute("user", user);
        model.addAttribute("studentList", studentList);
        model.addAttribute("latestImportBatch", latestImportBatch);

        return "teacher-students";
    }

    @PostMapping("/teacher/students/add")
    public String addStudent(@RequestParam String major,
            @RequestParam String className,
            @RequestParam String studentNo,
            @RequestParam String realName,
            HttpSession session) {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        saveOrUpdateStudent(major, className, studentNo, realName, null);

        logService.record(
                user,
                "教师添加学生",
                "教师 " + user.getRealName() + " 添加或更新学生：" + studentNo + " - " + realName);

        return "redirect:/teacher/students";
    }

    @PostMapping("/teacher/students/batch")
    public String batchAddStudents(@RequestParam String batchText,
            HttpSession session) {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        int count = 0;
        String[] lines = batchText.split("\\r?\\n");

        for (String line : lines) {
            if (line == null || line.trim().length() == 0) {
                continue;
            }

            String[] parts = line.split(",");

            if (parts.length < 4) {
                continue;
            }

            String major = parts[0].trim();
            String className = parts[1].trim();
            String studentNo = parts[2].trim();
            String realName = parts[3].trim();

            if (major.length() == 0 || className.length() == 0 || studentNo.length() == 0 || realName.length() == 0) {
                continue;
            }

            saveOrUpdateStudent(major, className, studentNo, realName, null);
            count++;
        }

        logService.record(
                user,
                "教师批量添加学生",
                "教师 " + user.getRealName() + " 通过文本批量添加或更新学生 " + count + " 人");

        return "redirect:/teacher/students";
    }

    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    @PostMapping("/teacher/students/import")
    public String importStudentsFromExcel(@RequestParam("file") MultipartFile file,
            HttpSession session) throws Exception {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (file == null || file.isEmpty()) {
            return "redirect:/teacher/students";
        }

        int count = 0;
        String importBatch = "EXCEL_" + System.currentTimeMillis();

        DataFormatter formatter = new DataFormatter();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                String major = formatter.formatCellValue(row.getCell(0)).trim();
                String className = formatter.formatCellValue(row.getCell(1)).trim();
                String studentNo = formatter.formatCellValue(row.getCell(2)).trim();
                String realName = formatter.formatCellValue(row.getCell(3)).trim();

                if (major.length() == 0 || className.length() == 0 || studentNo.length() == 0 || realName.length() == 0) {
                    continue;
                }

                // Only new accounts belong to this reversible batch.
                if (userRepository.findByUsername(studentNo) != null ||
                        userRepository.findByStudentNo(studentNo) != null) continue;
                saveOrUpdateStudent(major, className, studentNo, realName, importBatch);
                count++;
            }
        } catch (java.io.IOException | IllegalArgumentException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }

        logService.record(
                user,
                "教师导入学生",
                "教师 " + user.getRealName() + " 通过 Excel 新增学生 " + count + " 人，导入批次：" + importBatch);

        return "redirect:/teacher/students?added=" + count;
    }

    @PostMapping("/teacher/students/delete")
    public String deleteOneStudent(@RequestParam Integer studentId,
            HttpSession session) {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        UserAccount student = userRepository.findById(studentId).orElse(null);

        if (student == null || !"STUDENT".equals(student.getRole())) {
            return "redirect:/teacher/students";
        }

        deleteStudentAndSubmissions(student);

        logService.record(
                user,
                "教师删除学生",
                "教师 " + user.getRealName() + " 删除学生：" + student.getStudentNo() + " - " + student.getRealName());

        return "redirect:/teacher/students";
    }

    @PostMapping("/teacher/students/delete-batch")
    public String deleteBatchStudents(@RequestParam(value = "studentIds", required = false) List<Integer> studentIds,
            HttpSession session) {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (studentIds == null || studentIds.isEmpty()) {
            return "redirect:/teacher/students";
        }

        int count = 0;

        for (Integer studentId : studentIds) {
            UserAccount student = userRepository.findById(studentId).orElse(null);

            if (student != null && "STUDENT".equals(student.getRole())) {
                deleteStudentAndSubmissions(student);
                count++;
            }
        }

        logService.record(
                user,
                "教师批量删除学生",
                "教师 " + user.getRealName() + " 批量删除学生 " + count + " 人");

        return "redirect:/teacher/students";
    }

    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/teacher/students/undo-import")
    public String undoLatestImport(HttpSession session) {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        List<UserAccount> studentList = userRepository.findByRoleOrderByIdAsc("STUDENT");
        String latestImportBatch = findLatestImportBatch(studentList);

        if (latestImportBatch == null || latestImportBatch.length() == 0) {
            return "redirect:/teacher/students";
        }

        List<UserAccount> importedStudents = userRepository.findByImportBatch(latestImportBatch);
        // Never roll back a demo batch that already contains submitted work.
        for (UserAccount candidate : importedStudents) {
            if (!submissionRepository.findByStudentId(candidate.getId()).isEmpty()) {
                return "redirect:/teacher/students?undoBlocked=true";
            }
        }

        int count = 0;

        for (UserAccount student : importedStudents) {
            if (student != null && "STUDENT".equals(student.getRole())) {
                deleteStudentAndSubmissions(student);
                count++;
            }
        }

        logService.record(
                user,
                "教师撤销导入",
                "教师 " + user.getRealName() + " 撤销 Excel 导入批次：" + latestImportBatch + "，删除学生 " + count + " 人");

        return "redirect:/teacher/students";
    }

    @PostMapping("/teacher/students/reset-password")
    public String resetOneStudentPassword(@RequestParam Integer studentId,
            HttpSession session) {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        UserAccount student = userRepository.findById(studentId).orElse(null);

        if (student == null || !"STUDENT".equals(student.getRole())) {
            return "redirect:/teacher/students";
        }

        student.setPassword(DemoPasswords.initialStudentHash());
        student.setPasswordChanged(false);
        userRepository.save(student);

        logService.record(
                user,
                "恢复单个学生初始密码",
                "教师 " + user.getRealName() + " 将学生 " + student.getStudentNo() + " - " + student.getRealName()
                        + " 的密码恢复为临时密码");

        return "redirect:/teacher/students";
    }

    @PostMapping("/teacher/students/reset-passwords")
    public String resetAllStudentPasswords(HttpSession session) {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        List<UserAccount> studentList = userRepository.findByRoleOrderByIdAsc("STUDENT");

        for (UserAccount student : studentList) {
            student.setPassword(DemoPasswords.initialStudentHash());
            student.setPasswordChanged(false);
            userRepository.save(student);
        }

        logService.record(
                user,
                "恢复全部学生初始密码",
                "教师 " + user.getRealName() + " 将全部学生密码恢复为临时密码");

        return "redirect:/teacher/students";
    }

    private void saveOrUpdateStudent(String major,
            String className,
            String studentNo,
            String realName,
            String importBatch) {

        UserAccount student = userRepository.findByStudentNo(studentNo);

        if (student == null) {
            student = userRepository.findByUsername(studentNo);
        }

        if (student == null) {
            student = new UserAccount();
            student.setUsername(studentNo);
            student.setPassword(DemoPasswords.initialStudentHash());
            student.setRole("STUDENT");
            student.setCreateTime(LocalDateTime.now());
            student.setPasswordChanged(false);
            student.setImportBatch(importBatch);
        }

        if (!"STUDENT".equals(student.getRole())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        student.setMajor(major.trim());
        student.setClassName(className.trim());
        student.setStudentNo(studentNo);
        student.setRealName(realName);



        userRepository.save(student);
    }

    private void deleteStudentAndSubmissions(UserAccount student) {
        List<Submission> submissions = submissionRepository.findByStudentId(student.getId());

        if (submissions != null && !submissions.isEmpty()) {
            submissionRepository.deleteAll(submissions);
        }

        userRepository.delete(student);
    }

    private String findLatestImportBatch(List<UserAccount> studentList) {
        List<String> batchList = new ArrayList<String>();

        for (UserAccount student : studentList) {
            if (student.getImportBatch() != null && student.getImportBatch().trim().length() > 0) {
                batchList.add(student.getImportBatch());
            }
        }

        if (batchList.isEmpty()) {
            return null;
        }

        String latest = batchList.get(0);

        for (String batch : batchList) {
            if (batch.compareTo(latest) > 0) {
                latest = batch;
            }
        }

        return latest;
    }
}
