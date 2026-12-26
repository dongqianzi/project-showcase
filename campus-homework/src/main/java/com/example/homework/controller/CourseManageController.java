package com.example.homework.controller;

import com.example.homework.entity.Course;
import com.example.homework.entity.Homework;
import com.example.homework.entity.Submission;
import com.example.homework.entity.UserAccount;
import com.example.homework.repository.CourseRepository;
import com.example.homework.repository.HomeworkRepository;
import com.example.homework.repository.SubmissionRepository;
import com.example.homework.service.LogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class CourseManageController {

    private final CourseRepository courseRepository;
    private final HomeworkRepository homeworkRepository;
    private final SubmissionRepository submissionRepository;
    private final LogService logService;

    public CourseManageController(CourseRepository courseRepository,
            HomeworkRepository homeworkRepository,
            SubmissionRepository submissionRepository,
            LogService logService) {
        this.courseRepository = courseRepository;
        this.homeworkRepository = homeworkRepository;
        this.submissionRepository = submissionRepository;
        this.logService = logService;
    }

    @GetMapping("/teacher/courses")
    public String courseManagePage(HttpSession session, Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        List<Course> courseList = courseRepository.findByTeacherIdOrderByIdAsc(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("courseList", courseList);

        return "teacher-courses";
    }

    @PostMapping("/teacher/courses/add")
    public String addCourse(@RequestParam String courseName,
            @RequestParam String className,
            @RequestParam String description,
            HttpSession session) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        Course course = new Course();
        course.setTeacherId(user.getId());
        course.setCourseName(courseName);
        course.setClassName(className.trim());
        course.setDescription(description);
        course.setCreateTime(LocalDateTime.now());

        courseRepository.save(course);

        logService.record(
                user,
                "教师添加课程",
                "教师 " + user.getRealName() + " 添加课程：" + courseName + "，班级：" + className);

        return "redirect:/teacher/courses";
    }

    @PostMapping("/teacher/courses/batch")
    public String batchAddCourses(@RequestParam String batchText,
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

            if (parts.length < 2) {
                continue;
            }

            String courseName = parts[0].trim();
            String className = parts[1].trim();
            String description = "";

            if (parts.length >= 3) {
                description = parts[2].trim();
            }

            if (courseName.length() == 0 || className.length() == 0) {
                continue;
            }

            Course course = new Course();
            course.setTeacherId(user.getId());
            course.setCourseName(courseName);
            course.setClassName(className.trim());
            course.setDescription(description);
            course.setCreateTime(LocalDateTime.now());

            courseRepository.save(course);
            count++;
        }

        logService.record(
                user,
                "教师批量添加课程",
                "教师 " + user.getRealName() + " 批量添加课程 " + count + " 门");

        return "redirect:/teacher/courses";
    }

    @PostMapping("/teacher/courses/delete")
    public String deleteOneCourse(@RequestParam Integer courseId,
            HttpSession session) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        Course course = courseRepository.findById(courseId).orElse(null);

        if (course == null || !course.getTeacherId().equals(user.getId())) {
            return "redirect:/teacher/courses";
        }

        deleteCourseWithHomeworkAndSubmissions(course);

        logService.record(
                user,
                "教师删除课程",
                "教师 " + user.getRealName() + " 删除课程：" + course.getCourseName() + "，班级：" + course.getClassName());

        return "redirect:/teacher/courses";
    }

    @PostMapping("/teacher/courses/delete-batch")
    public String deleteBatchCourses(@RequestParam(value = "courseIds", required = false) List<Integer> courseIds,
            HttpSession session) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (courseIds == null || courseIds.isEmpty()) {
            return "redirect:/teacher/courses";
        }

        int count = 0;

        for (Integer courseId : courseIds) {
            Course course = courseRepository.findById(courseId).orElse(null);

            if (course != null && course.getTeacherId().equals(user.getId())) {
                deleteCourseWithHomeworkAndSubmissions(course);
                count++;
            }
        }

        logService.record(
                user,
                "教师批量删除课程",
                "教师 " + user.getRealName() + " 批量删除课程 " + count + " 门");

        return "redirect:/teacher/courses";
    }

    private void deleteCourseWithHomeworkAndSubmissions(Course course) {
        List<Homework> homeworkList = homeworkRepository.findByCourseIdOrderByPublishTimeDesc(course.getId());

        for (Homework homework : homeworkList) {
            List<Submission> submissionList = submissionRepository.findByHomeworkId(homework.getId());

            if (submissionList != null && !submissionList.isEmpty()) {
                submissionRepository.deleteAll(submissionList);
            }

            homeworkRepository.delete(homework);
        }

        courseRepository.delete(course);
    }
}