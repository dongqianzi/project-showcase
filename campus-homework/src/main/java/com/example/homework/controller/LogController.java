package com.example.homework.controller;

import com.example.homework.entity.ServerLog;
import com.example.homework.entity.UserAccount;
import com.example.homework.repository.ServerLogRepository;
import com.example.homework.service.LogService;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import javax.servlet.http.HttpSession;
import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class LogController {

    private final ServerLogRepository serverLogRepository;
    private final LogService logService;

    public LogController(ServerLogRepository serverLogRepository,
            LogService logService) {
        this.serverLogRepository = serverLogRepository;
        this.logService = logService;
    }

    @GetMapping("/teacher/logs")
    public String logPage(HttpSession session, Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"TEACHER".equals(user.getRole())) {
            return "redirect:/student/home";
        }

        List<ServerLog> logList = serverLogRepository.findAllByOrderByCreateTimeDesc();

        model.addAttribute("user", user);
        model.addAttribute("logList", logList);

        return "teacher-logs";
    }

    @GetMapping("/teacher/logs/export")
    public ResponseEntity<byte[]> exportLogs(HttpSession session) throws Exception {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null || !"TEACHER".equals(user.getRole())) {
            return ResponseEntity.notFound().build();
        }

        List<ServerLog> logList = serverLogRepository.findAllByOrderByCreateTimeDesc();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("服务器运行日志");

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
        titleCell.setCellValue("校园作业提交与批改系统 - 服务器运行日志");
        titleCell.setCellStyle(titleStyle);

        Row exportTimeRow = sheet.createRow(1);
        exportTimeRow.createCell(0).setCellValue("导出时间：");
        exportTimeRow.createCell(1).setCellValue(LocalDateTime.now().toString());

        Row headerRow = sheet.createRow(3);

        String[] headers = {
                "序号",
                "时间",
                "操作用户",
                "操作类型",
                "备注"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowIndex = 4;
        int index = 1;

        for (ServerLog log : logList) {
            Row row = sheet.createRow(rowIndex++);

            row.createCell(0).setCellValue(index++);

            if (log.getCreateTime() == null) {
                row.createCell(1).setCellValue("-");
            } else {
                row.createCell(1).setCellValue(log.getCreateTime().toString());
            }

            row.createCell(2).setCellValue(log.getUsername() == null ? "-" : log.getUsername());
            row.createCell(3).setCellValue(log.getOperation() == null ? "-" : log.getOperation());
            row.createCell(4).setCellValue(log.getDetail() == null ? "-" : log.getDetail());
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        logService.record(
                user,
                "教师导出日志",
                "教师 " + user.getRealName() + " 导出服务器运行日志 Excel 表，共 " + logList.size() + " 条记录");

        String fileName = "服务器运行日志.xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(outputStream.toByteArray());
    }
}