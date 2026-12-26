package com.example.homework.controller;

import com.example.homework.entity.Course;
import com.example.homework.entity.Homework;
import com.example.homework.entity.Submission;
import com.example.homework.entity.UserAccount;
import com.example.homework.repository.CourseRepository;
import com.example.homework.repository.HomeworkRepository;
import com.example.homework.repository.SubmissionRepository;
import com.example.homework.service.LogService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;
import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Controller
public class StudentController {

    private final HomeworkRepository homeworkRepository;
    private final SubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;
    private final LogService logService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public StudentController(HomeworkRepository homeworkRepository,
            SubmissionRepository submissionRepository,
            CourseRepository courseRepository,
            LogService logService) {
        this.homeworkRepository = homeworkRepository;
        this.submissionRepository = submissionRepository;
        this.courseRepository = courseRepository;
        this.logService = logService;
    }

    @GetMapping("/student/homework/{id}")
    public String homeworkRedirect(@PathVariable Integer id) {
        return "redirect:/student/homework/" + id + "/detail";
    }

    @GetMapping("/student/homework/{id}/detail")
    public String detailPage(@PathVariable Integer id,
            HttpSession session,
            Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"STUDENT".equals(user.getRole())) {
            return "redirect:/teacher/home";
        }

        Homework homework = homeworkRepository.findById(id).orElse(null);

        if (homework == null) {
            return "redirect:/student/home";
        }

        if (!studentCanAccessHomework(user, homework)) {
            return "redirect:/student/home";
        }

        Submission submission = submissionRepository.findByHomeworkIdAndStudentId(id, user.getId());

        Course course = null;

        if (homework.getCourseId() != null) {
            course = courseRepository.findById(homework.getCourseId()).orElse(null);
        }

        model.addAttribute("user", user);
        model.addAttribute("homework", homework);
        model.addAttribute("submission", submission);
        model.addAttribute("course", course);

        return "student-detail";
    }

    @GetMapping("/student/homework/{id}/upload")
    public String uploadPage(@PathVariable Integer id,
            HttpSession session,
            Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"STUDENT".equals(user.getRole())) {
            return "redirect:/teacher/home";
        }

        Homework homework = homeworkRepository.findById(id).orElse(null);

        if (homework == null) {
            return "redirect:/student/home";
        }

        if (!studentCanAccessHomework(user, homework)) {
            return "redirect:/student/home";
        }

        Submission submission = submissionRepository.findByHomeworkIdAndStudentId(id, user.getId());

        model.addAttribute("user", user);
        model.addAttribute("homework", homework);
        model.addAttribute("submission", submission);

        return "student-upload";
    }

    @PostMapping("/student/homework/{id}/upload")
    public String uploadHomework(@PathVariable Integer id,
            @RequestParam("file") MultipartFile file,
            HttpSession session) throws Exception {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"STUDENT".equals(user.getRole())) {
            return "redirect:/teacher/home";
        }

        Homework homework = homeworkRepository.findById(id).orElse(null);

        if (homework == null) {
            return "redirect:/student/home";
        }

        if (!studentCanAccessHomework(user, homework)) {
            return "redirect:/student/home";
        }

        if (file == null || file.isEmpty()) {
            return "redirect:/student/homework/" + id + "/upload";
        }

        StoredUpload saved = new StoredUpload(uploadDir, "homework_" + id, file);
        String originalFileName = saved.name;
        Submission submission = submissionRepository.findByHomeworkIdAndStudentId(id, user.getId());

        if (submission == null) {
            submission = new Submission();
            submission.setHomeworkId(id);
            submission.setStudentId(user.getId());
        }

        submission.setFileName(originalFileName);
        submission.setFilePath(saved.path);
        submission.setSubmitTime(LocalDateTime.now());
        submission.setGradeTime(null);
        submission.setScore(null);
        submission.setComment(null);

        if (homework.getDeadline() != null && LocalDateTime.now().isAfter(homework.getDeadline())) {
            submission.setStatus("LATE");
        } else {
            submission.setStatus("SUBMITTED");
        }

        submissionRepository.save(submission);

        logService.record(
                user,
                "学生提交作业",
                "学生 " + user.getRealName() + " 提交作业《" + homework.getTitle() + "》，文件名：" + originalFileName);

        return "redirect:/student/homework/" + id + "/detail";
    }

    @GetMapping("/student/homework/{id}/attachment")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Integer id,
            HttpSession session) throws Exception {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null || !"STUDENT".equals(user.getRole())) {
            return ResponseEntity.notFound().build();
        }

        Homework homework = homeworkRepository.findById(id).orElse(null);

        if (homework == null) {
            return ResponseEntity.notFound().build();
        }

        if (!studentCanAccessHomework(user, homework)) {
            return ResponseEntity.notFound().build();
        }

        if (homework.getAttachmentPath() == null) {
            return ResponseEntity.notFound().build();
        }

        File file = new File(homework.getAttachmentPath());

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);

        String encodedFileName = URLEncoder.encode(homework.getAttachmentName(), StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");

        logService.record(
                user,
                "学生下载教师附件",
                "学生 " + user.getRealName() + " 下载作业《" + homework.getTitle() + "》的教师附件：" + homework.getAttachmentName());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .body(resource);
    }

    private boolean studentCanAccessHomework(UserAccount student, Homework homework) {
        if (student == null || homework == null) {
            return false;
        }

        if (homework.getCourseId() == null) {
            return false;
        }

        Course course = courseRepository.findById(homework.getCourseId()).orElse(null);

        if (course == null) {
            return false;
        }

        if (course.getClassName() == null || student.getClassName() == null) {
            return false;
        }

        String courseClassName = course.getClassName().trim();
        String studentClassName = student.getClassName().trim();

        if (courseClassName.length() == 0 || studentClassName.length() == 0) {
            return false;
        }

        return courseClassName.equals(studentClassName);
    }
}