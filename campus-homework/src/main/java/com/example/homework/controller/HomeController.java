package com.example.homework.controller;

import com.example.homework.entity.Course;
import com.example.homework.entity.Homework;
import com.example.homework.entity.Submission;
import com.example.homework.entity.UserAccount;
import com.example.homework.repository.CourseRepository;
import com.example.homework.repository.HomeworkRepository;
import com.example.homework.repository.SubmissionRepository;
import com.example.homework.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class HomeController {

    private final HomeworkRepository homeworkRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public HomeController(HomeworkRepository homeworkRepository,
            SubmissionRepository submissionRepository,
            UserRepository userRepository,
            CourseRepository courseRepository) {
        this.homeworkRepository = homeworkRepository;
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping("/teacher/home")
    public String teacherHome(HttpSession session, Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        List<Homework> homeworkList = homeworkRepository.findByTeacherIdOrderByPublishTimeDesc(user.getId());
        List<UserAccount> studentList = userRepository.findByRoleOrderByIdAsc("STUDENT");

        Map<Integer, Long> submitCountMap = new HashMap<Integer, Long>();

        Map<Integer, Long> classStudentCountMap = new HashMap<Integer, Long>();

        Map<Integer, Course> courseMap = new HashMap<Integer, Course>();

        int submittedCount = 0;
        int waitingGradeCount = 0;

        Map<String, Set<Integer>> members = new HashMap<>();
        for (UserAccount student : studentList) {
            if (student.getClassName() != null) {
                members.computeIfAbsent(student.getClassName().trim(), key -> new HashSet<>()).add(student.getId());
            }
        }
        Map<Integer, Course> courses = new HashMap<>();
        for (Course c : courseRepository.findByTeacherIdOrderByIdAsc(user.getId())) courses.put(c.getId(), c);
        List<Integer> ids = new ArrayList<>();
        for (Homework homework : homeworkList) {
            Integer id = homework.getId();
            ids.add(id);
            Course course = courses.get(homework.getCourseId());
            courseMap.put(id, course);
            submitCountMap.put(id, 0L);
            Set<Integer> roster = course == null ? null : members.get(course.getClassName());
            classStudentCountMap.put(id, roster == null ? 0L : (long) roster.size());
        }
        if (!ids.isEmpty()) {
            for (Submission sub : submissionRepository.findByHomeworkIdIn(ids)) {
                Integer id = sub.getHomeworkId();
                Course course = courseMap.get(id);
                Set<Integer> roster = course == null ? null : members.get(course.getClassName());
                if (roster == null || !roster.contains(sub.getStudentId())) continue;
                submitCountMap.put(id, submitCountMap.get(id) + 1L);
                submittedCount++;
                if (!"GRADED".equals(sub.getStatus()) && !"LATE_GRADED".equals(sub.getStatus())) {
                    waitingGradeCount++;
                }
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("homeworkList", homeworkList);
        model.addAttribute("submitCountMap", submitCountMap);

        model.addAttribute("classStudentCountMap",classStudentCountMap);

        model.addAttribute("courseMap", courseMap);

        model.addAttribute("homeworkCount", homeworkList.size());
        model.addAttribute("studentCount", studentList.size());

        /*
         * 这里同时传两套变量名，防止前端页面用的名字不一致
         */
        model.addAttribute("submittedCount", submittedCount);
        model.addAttribute("submissionCount", submittedCount);

        model.addAttribute("waitingGradeCount", waitingGradeCount);
        model.addAttribute("pendingCount", waitingGradeCount);

        return "teacher-home";
    }
    @GetMapping("/student/home")
    public String studentHome(HttpSession session, Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"STUDENT".equals(user.getRole())) {
            return "redirect:/teacher/home";
        }

        /*
         * 关键修改：
         * 学生不再查询全部作业。
         * 先根据当前学生的班级，筛选出该学生所属班级的课程；
         * 再只查询这些课程下发布的作业。
         */
        List<Course> allCourseList = courseRepository.findAllByOrderByIdAsc();

        List<Course> matchedCourseList = new ArrayList<Course>();
        List<Integer> matchedCourseIds = new ArrayList<Integer>();

        for (Course course : allCourseList) {
            if (courseMatchesStudent(course, user)) {
                matchedCourseList.add(course);
                matchedCourseIds.add(course.getId());
            }
        }

        List<Homework> homeworkList = new ArrayList<Homework>();

        if (!matchedCourseIds.isEmpty()) {
            homeworkList = homeworkRepository.findByCourseIdIn(matchedCourseIds);
        }

        homeworkList.sort((h1, h2) -> {
            LocalDateTime t1 = h1.getPublishTime();
            LocalDateTime t2 = h2.getPublishTime();

            if (t1 == null && t2 == null) {
                return 0;
            }

            if (t1 == null) {
                return 1;
            }

            if (t2 == null) {
                return -1;
            }

            return t2.compareTo(t1);
        });

        Map<Integer, Submission> submissionMap = new HashMap<Integer, Submission>();
        Map<Integer, Course> courseMap = new HashMap<Integer, Course>();
        Map<Integer, UserAccount> teacherMap = new HashMap<Integer, UserAccount>();

        Set<Integer> teacherIdSet = new HashSet<Integer>();
        List<UserAccount> teacherList = new ArrayList<UserAccount>();

        for (Homework homework : homeworkList) {
            Submission submission = submissionRepository.findByHomeworkIdAndStudentId(homework.getId(), user.getId());
            submissionMap.put(homework.getId(), submission);

            if (homework.getCourseId() != null) {
                Course course = courseRepository.findById(homework.getCourseId()).orElse(null);
                courseMap.put(homework.getId(), course);
            }

            UserAccount teacher = userRepository.findById(homework.getTeacherId()).orElse(null);

            if (teacher != null) {
                teacherMap.put(homework.getId(), teacher);

                if (!teacherIdSet.contains(teacher.getId())) {
                    teacherIdSet.add(teacher.getId());
                    teacherList.add(teacher);
                }
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("homeworkList", homeworkList);
        model.addAttribute("submissionMap", submissionMap);
        model.addAttribute("courseMap", courseMap);
        model.addAttribute("teacherMap", teacherMap);
        model.addAttribute("teacherList", teacherList);
        model.addAttribute("courseList", matchedCourseList);

        return "student-home";
    }

    private boolean courseMatchesStudent(Course course, UserAccount student) {
        if (course == null || student == null) {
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
