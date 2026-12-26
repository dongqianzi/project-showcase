package com.example.homework.controller;

import com.example.homework.entity.Course;
import com.example.homework.entity.Homework;
import com.example.homework.entity.Submission;
import com.example.homework.entity.UserAccount;
import com.example.homework.repository.CourseRepository;
import com.example.homework.repository.HomeworkRepository;
import com.example.homework.repository.SubmissionRepository;
import com.example.homework.repository.UserRepository;
import com.example.homework.service.LogService;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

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
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Controller
public class TeacherController {

    private final HomeworkRepository homeworkRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LogService logService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public TeacherController(HomeworkRepository homeworkRepository,
            SubmissionRepository submissionRepository,
            UserRepository userRepository,
            CourseRepository courseRepository,
            LogService logService) {
        this.homeworkRepository = homeworkRepository;
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.logService = logService;
    }

    private Course courseOf(Homework homework) {
        return homework.getCourseId() == null ? null :
                courseRepository.findById(homework.getCourseId()).orElse(null);
    }

    private List<UserAccount> roster(Course course) {
        if (course == null || course.getClassName() == null || course.getClassName().trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return userRepository.findByRoleAndClassNameOrderByIdAsc("STUDENT", course.getClassName().trim());
    }

    private boolean belongsToClass(Submission submission, Homework homework) {
        Course course = courseOf(homework);
        UserAccount student = userRepository.findById(submission.getStudentId()).orElse(null);
        return course != null && student != null && "STUDENT".equals(student.getRole())
                && course.getClassName() != null && !course.getClassName().trim().isEmpty()
                && course.getClassName().trim().equals(student.getClassName());
    }

    @GetMapping("/teacher/homework/{id}/submissions")
    public String submissionsPage(@PathVariable Integer id,
            HttpSession session,
            Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        Homework homework = homeworkRepository.findById(id).orElse(null);

        if (homework == null || !homework.getTeacherId().equals(user.getId())) {
            return "redirect:/teacher/home";
        }

        Course targetCourse = courseOf(homework);
        List<UserAccount> studentList = roster(targetCourse);

        List<Submission> submissionList = submissionRepository.findByHomeworkId(id);

        Map<Integer, Submission> submissionMap = new HashMap<Integer, Submission>();

        for (Submission submission : submissionList) {
            submissionMap.put(submission.getStudentId(), submission);
        }

        int totalStudents = studentList.size();
        int submittedCount = 0;
        int unsubmittedCount = 0;
        int gradedCount = 0;
        int waitingGradeCount = 0;

        ScoreBands bands = new ScoreBands();
        int scoreCount = 0;
        int scoreTotal = 0;
        Integer maxScore = null;
        Integer minScore = null;

        for (UserAccount student : studentList) {
            Submission submission = submissionMap.get(student.getId());

            if (submission == null) {
                unsubmittedCount++;
                continue;
            }

            submittedCount++;

            if ("GRADED".equals(submission.getStatus())) {
                gradedCount++;

                if (submission.getScore() != null) {
                    int score = submission.getScore();

                    bands.add(score);
                    scoreTotal += score;
                    scoreCount++;

                    if (maxScore == null || score > maxScore) {
                        maxScore = score;
                    }

                    if (minScore == null || score < minScore) {
                        minScore = score;
                    }
                }
            } else {
                waitingGradeCount++;
            }
        }

        double averageScore = 0;

        if (scoreCount > 0) {
            averageScore = scoreTotal * 1.0 / scoreCount;
        }

        double submitRate = 0;

        if (totalStudents > 0) {
            submitRate = submittedCount * 100.0 / totalStudents;
        }

        model.addAttribute("user", user);
        model.addAttribute("homework", homework);
        model.addAttribute("studentList", studentList);
        model.addAttribute("submissionMap", submissionMap);
        model.addAttribute("targetCourse", targetCourse);

        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("submittedCount", submittedCount);
        model.addAttribute("unsubmittedCount", unsubmittedCount);
        model.addAttribute("gradedCount", gradedCount);
        model.addAttribute("waitingGradeCount", waitingGradeCount);
        model.addAttribute("bands", bands.rows());
        model.addAttribute("averageScore", scoreCount == 0 ? "—" : String.format("%.1f", averageScore));
        model.addAttribute("maxScore", maxScore == null ? "-" : maxScore);
        model.addAttribute("minScore", minScore == null ? "-" : minScore);
        model.addAttribute("submitRate", String.format("%.1f", submitRate));

        return "teacher-submissions";
    }

    @GetMapping("/teacher/submission/download/{id}")
    public ResponseEntity<Resource> downloadSubmission(@PathVariable Integer id,
            HttpSession session) throws Exception {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null || !"TEACHER".equals(user.getRole())) {
            return ResponseEntity.notFound().build();
        }

        Submission submission = submissionRepository.findById(id).orElse(null);

        if (submission == null) {
            return ResponseEntity.notFound().build();
        }

        Homework homework = homeworkRepository.findById(submission.getHomeworkId()).orElse(null);

        if (homework == null || !homework.getTeacherId().equals(user.getId()) || !belongsToClass(submission, homework)) {
            return ResponseEntity.notFound().build();
        }

        File file = new File(submission.getFilePath());

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        logService.record(
                user,
                "教师下载学生作业",
                "教师 " + user.getRealName() + " 下载学生提交文件：" + submission.getFileName());

        Resource resource = new FileSystemResource(file);

        String encodedFileName = URLEncoder.encode(submission.getFileName(), StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .body(resource);
    }

    @GetMapping("/teacher/homework/{id}/download-zip")
    public ResponseEntity<byte[]> downloadHomeworkZip(@PathVariable Integer id,
            HttpSession session) throws Exception {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null || !"TEACHER".equals(user.getRole())) {
            return ResponseEntity.notFound().build();
        }

        Homework homework = homeworkRepository.findById(id).orElse(null);

        if (homework == null || !homework.getTeacherId().equals(user.getId())) {
            return ResponseEntity.notFound().build();
        }

        List<Submission> submissionList = submissionRepository.findByHomeworkId(id);

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream);

        Map<Integer, UserAccount> byId = new HashMap<>();
        for (UserAccount member : roster(courseOf(homework))) byId.put(member.getId(), member);
        int fileCount = 0;
        StringBuilder missingFileInfo = new StringBuilder();

        for (Submission submission : submissionList) {
            if (submission == null || !byId.containsKey(submission.getStudentId()) || submission.getFilePath() == null) {
                continue;
            }

            File file = new File(submission.getFilePath());

            if (!file.exists() || !file.isFile()) {
                missingFileInfo.append("提交记录ID：")
                        .append(submission.getId())
                        .append("，文件不存在：")
                        .append(submission.getFileName())
                        .append("\n");
                continue;
            }

            UserAccount student = byId.get(submission.getStudentId());
            String studentNo = student.getStudentNo() == null ? "未知学号" : student.getStudentNo();
            String studentName = student.getRealName() == null ? "未知姓名" : student.getRealName();

            String zipFileName = studentNo + "_" + studentName + "_" + submission.getFileName();
            zipFileName = cleanFileName(zipFileName);

            ZipEntry zipEntry = new ZipEntry(zipFileName);
            zipOutputStream.putNextEntry(zipEntry);

            FileInputStream fileInputStream = new FileInputStream(file);

            byte[] buffer = new byte[4096];
            int len;

            while ((len = fileInputStream.read(buffer)) != -1) {
                zipOutputStream.write(buffer, 0, len);
            }

            fileInputStream.close();
            zipOutputStream.closeEntry();

            fileCount++;
        }

        if (fileCount == 0) {
            ZipEntry emptyEntry = new ZipEntry("暂无可下载提交文件.txt");
            zipOutputStream.putNextEntry(emptyEntry);
            zipOutputStream.write("当前作业暂无可下载的学生提交文件。".getBytes(StandardCharsets.UTF_8));
            zipOutputStream.closeEntry();
        }

        if (missingFileInfo.length() > 0) {
            ZipEntry missingEntry = new ZipEntry("文件缺失说明.txt");
            zipOutputStream.putNextEntry(missingEntry);
            zipOutputStream.write(missingFileInfo.toString().getBytes(StandardCharsets.UTF_8));
            zipOutputStream.closeEntry();
        }

        zipOutputStream.close();

        String zipName = cleanFileName(homework.getTitle()) + "_学生提交文件.zip";
        String encodedZipName = URLEncoder.encode(zipName, StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");

        logService.record(
                user,
                "教师批量下载作业",
                "教师 " + user.getRealName() + " 批量下载作业《" + homework.getTitle() + "》的学生提交文件，共 " + fileCount + " 个文件");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedZipName)
                .header(HttpHeaders.CONTENT_TYPE, "application/zip")
                .body(byteArrayOutputStream.toByteArray());
    }

    @GetMapping("/teacher/homework/{id}/export-score")
    public ResponseEntity<byte[]> exportScoreExcel(@PathVariable Integer id,
            HttpSession session) throws Exception {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null || !"TEACHER".equals(user.getRole())) {
            return ResponseEntity.notFound().build();
        }

        Homework homework = homeworkRepository.findById(id).orElse(null);

        if (homework == null || !homework.getTeacherId().equals(user.getId())) {
            return ResponseEntity.notFound().build();
        }

        List<UserAccount> studentList = roster(courseOf(homework));
        List<Submission> submissionList = submissionRepository.findByHomeworkId(id);

        Map<Integer, Submission> submissionMap = new HashMap<Integer, Submission>();

        for (Submission submission : submissionList) {
            submissionMap.put(submission.getStudentId(), submission);
        }

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("成绩表");

        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 16);
        titleStyle.setFont(titleFont);

        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(homework.getTitle() + " - 成绩表");
        titleCell.setCellStyle(titleStyle);

        Row headerRow = sheet.createRow(2);

        String[] headers = {
                "序号",
                "学生姓名",
                "专业",
                "班级",
                "学号",
                "提交状态",
                "提交时间",
                "提交文件",
                "分数",
                "评语"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowIndex = 3;
        int index = 1;

        for (UserAccount student : studentList) {
            Submission submission = submissionMap.get(student.getId());

            Row row = sheet.createRow(rowIndex++);

            row.createCell(0).setCellValue(index++);
            row.createCell(1).setCellValue(student.getRealName() == null ? "" : student.getRealName());
            row.createCell(2).setCellValue(student.getMajor() == null ? "" : student.getMajor());
            row.createCell(3).setCellValue(student.getClassName() == null ? "" : student.getClassName());
            row.createCell(4).setCellValue(student.getStudentNo() == null ? "" : student.getStudentNo());
            row.createCell(5).setCellValue(getSubmissionStatusText(submission));

            if (submission == null || submission.getSubmitTime() == null) {
                row.createCell(6).setCellValue("-");
            } else {
                row.createCell(6).setCellValue(submission.getSubmitTime().toString());
            }

            if (submission == null || submission.getFileName() == null) {
                row.createCell(7).setCellValue("-");
            } else {
                row.createCell(7).setCellValue(submission.getFileName());
            }

            if (submission == null || submission.getScore() == null) {
                row.createCell(8).setCellValue("-");
            } else {
                row.createCell(8).setCellValue(submission.getScore());
            }

            if (submission == null || submission.getComment() == null) {
                row.createCell(9).setCellValue("-");
            } else {
                row.createCell(9).setCellValue(submission.getComment());
            }
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        String excelName = cleanFileName(homework.getTitle()) + "_成绩表.xlsx";
        String encodedExcelName = URLEncoder.encode(excelName, StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");

        logService.record(
                user,
                "教师导出成绩表",
                "教师 " + user.getRealName() + " 导出作业《" + homework.getTitle() + "》的 Excel 成绩表");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedExcelName)
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(outputStream.toByteArray());
    }

    @GetMapping("/teacher/submission/grade/{id}")
    public String gradePage(@PathVariable Integer id,
            HttpSession session,
            Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        Submission submission = submissionRepository.findById(id).orElse(null);

        if (submission == null) {
            return "redirect:/teacher/home";
        }

        Homework homework = homeworkRepository.findById(submission.getHomeworkId()).orElse(null);

        if (homework == null || !homework.getTeacherId().equals(user.getId()) || !belongsToClass(submission, homework)) {
            return "redirect:/teacher/home";
        }

        UserAccount student = userRepository.findById(submission.getStudentId()).orElse(null);

        model.addAttribute("user", user);
        model.addAttribute("submission", submission);
        model.addAttribute("homework", homework);
        model.addAttribute("student", student);

        return "teacher-grade";
    }

    @PostMapping("/teacher/submission/grade/{id}")
    public String gradeSubmission(@PathVariable Integer id,
            @RequestParam Integer score,
            @RequestParam String comment,
            HttpSession session) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        Submission submission = submissionRepository.findById(id).orElse(null);

        if (submission == null) {
            return "redirect:/teacher/home";
        }

        Homework homework = homeworkRepository.findById(submission.getHomeworkId()).orElse(null);

        if (homework == null || !homework.getTeacherId().equals(user.getId()) || !belongsToClass(submission, homework)) {
            return "redirect:/teacher/home";
        }

        if (score < 0 || score > 100) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        submission.setGradeTime(LocalDateTime.now());
        submission.setScore(score);
        submission.setComment(comment);
        submission.setStatus("GRADED");

        submissionRepository.save(submission);

        logService.record(
                user,
                "教师批改作业",
                "教师 " + user.getRealName() + " 批改作业《" + homework.getTitle() + "》，提交记录 ID：" + submission.getId() + "，分数："
                        + score);

        return "redirect:/teacher/homework/" + submission.getHomeworkId() + "/submissions";
    }

    @GetMapping("/teacher/homework/publish")
    public String publishPage(HttpSession session, Model model) {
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

        return "teacher-publish";
    }

    @PostMapping("/teacher/homework/publish")
    public String publishHomework(@RequestParam Integer courseId,
            @RequestParam String title,
            @RequestParam String requirement,
            @RequestParam String deadline,
            @RequestParam(value = "file", required = false) MultipartFile file,
            HttpSession session) throws Exception {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        Course course = courseRepository.findById(courseId).orElse(null);

        if (course == null || !course.getTeacherId().equals(user.getId())) {
            return "redirect:/teacher/homework/publish";
        }

        Homework homework = new Homework();
        homework.setTeacherId(user.getId());
        homework.setCourseId(courseId);
        homework.setTitle(title);
        homework.setRequirement(requirement);
        try {
            homework.setDeadline(LocalDateTime.parse(deadline));
        } catch (java.time.format.DateTimeParseException ex) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        homework.setPublishTime(LocalDateTime.now());

        if (file != null && !file.isEmpty()) {
            StoredUpload saved = new StoredUpload(uploadDir, "teacher_files", file);
            homework.setAttachmentName(saved.name);
            homework.setAttachmentPath(saved.path);
        }

        homeworkRepository.save(homework);

        logService.record(
                user,
                "教师发布作业",
                "教师 " + user.getRealName() + " 在课程《" + course.getCourseName() + "》发布作业：" + title);

        return "redirect:/teacher/home";
    }

    @PostMapping("/teacher/homework/delete")
    public String deleteOneHomework(@RequestParam Integer homeworkId,
            HttpSession session) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        Homework homework = homeworkRepository.findById(homeworkId).orElse(null);

        if (homework == null || !homework.getTeacherId().equals(user.getId())) {
            return "redirect:/teacher/home";
        }

        String title = homework.getTitle();

        deleteHomeworkWithSubmissions(homework);

        logService.record(
                user,
                "教师删除作业",
                "教师 " + user.getRealName() + " 删除作业：" + title);

        return "redirect:/teacher/home";
    }

    @PostMapping("/teacher/homework/delete-batch")
    public String deleteBatchHomework(@RequestParam(value = "homeworkIds", required = false) List<Integer> homeworkIds,
            HttpSession session) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        if (homeworkIds == null || homeworkIds.isEmpty()) {
            return "redirect:/teacher/home";
        }

        int count = 0;

        for (Integer homeworkId : homeworkIds) {
            Homework homework = homeworkRepository.findById(homeworkId).orElse(null);

            if (homework != null && homework.getTeacherId().equals(user.getId())) {
                deleteHomeworkWithSubmissions(homework);
                count++;
            }
        }

        logService.record(
                user,
                "教师批量删除作业",
                "教师 " + user.getRealName() + " 批量删除作业 " + count + " 个");

        return "redirect:/teacher/home";
    }

    private void deleteHomeworkWithSubmissions(Homework homework) {
        List<Submission> submissionList = submissionRepository.findByHomeworkId(homework.getId());

        if (submissionList != null && !submissionList.isEmpty()) {
            for (Submission submission : submissionList) {
                deleteFileIfExists(submission.getFilePath());
            }

            submissionRepository.deleteAll(submissionList);
        }

        deleteFileIfExists(homework.getAttachmentPath());

        homeworkRepository.delete(homework);
    }

    private void deleteFileIfExists(String filePath) {
        if (filePath == null || filePath.trim().length() == 0) {
            return;
        }

        File file = new File(filePath);

        if (file.exists() && file.isFile()) {
            file.delete();
        }
    }

    private String getSubmissionStatusText(Submission submission) {
        if (submission == null) {
            return "未提交";
        }

        if ("GRADED".equals(submission.getStatus())) {
            return "已批改";
        }

        if ("LATE".equals(submission.getStatus())) {
            return "逾期提交";
        }

        if ("LATE_GRADED".equals(submission.getStatus())) {
            return "逾期已批改";
        }

        return "已提交";
    }

    private String cleanFileName(String fileName) {
        if (fileName == null || fileName.trim().length() == 0) {
            return "未命名文件";
        }

        return fileName
                .replace("\\", "_")
                .replace("/", "_")
                .replace(":", "_")
                .replace("*", "_")
                .replace("?", "_")
                .replace("\"", "_")
                .replace("<", "_")
                .replace(">", "_")
                .replace("|", "_");
    }
}