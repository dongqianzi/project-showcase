package com.example.homework.controller;

import com.example.homework.entity.UserAccount;
import com.example.homework.repository.UserRepository;
import com.example.homework.service.LogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final LogService logService;

    public AuthController(UserRepository userRepository, LogService logService) {
        this.userRepository = userRepository;
        this.logService = logService;
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            javax.servlet.http.HttpServletRequest request,
            Model model) {

        UserAccount user = userRepository.findByUsername(username);

        if (user == null || !DemoPasswords.matches(password, user.getPassword())) {
            model.addAttribute("error", "账号或密码错误，请重新输入");
            return "login";
        }

        request.changeSessionId();
        session.setAttribute("loginUser", user);

        if ("TEACHER".equals(user.getRole())) {
            logService.record(user, "教师登录", "教师账号 " + user.getUsername() + " 登录系统");
            return "redirect:/teacher/home";
        }

        logService.record(user, "学生登录", "学生账号 " + user.getUsername() + " 登录系统");

        if (user.getPasswordChanged() == null || !user.getPasswordChanged()) {
            return "redirect:/change-password";
        }

        return "redirect:/student/home";
    }

    @GetMapping("/change-password")
    public String changePasswordPage(HttpSession session, Model model) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"STUDENT".equals(user.getRole())) {
            return "redirect:/teacher/home";
        }

        model.addAttribute("user", user);
        return "change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session,
            Model model) {

        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/";
        }

        if (!"STUDENT".equals(user.getRole())) {
            return "redirect:/teacher/home";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("user", user);
            model.addAttribute("error", "两次输入的密码不一致");
            return "change-password";
        }

        if (!isValidPassword(newPassword)) {
            model.addAttribute("user", user);
            model.addAttribute("error", "密码必须同时包含数字、小写字母和大写字母，且长度不少于 6 位");
            return "change-password";
        }

        UserAccount latestUser = userRepository.findById(user.getId()).orElse(null);

        if (latestUser == null) {
            return "redirect:/";
        }

        latestUser.setPassword(DemoPasswords.hash(newPassword));
        latestUser.setPasswordChanged(true);

        userRepository.save(latestUser);

        session.setAttribute("loginUser", latestUser);

        logService.record(
                latestUser,
                "学生修改密码",
                "学生 " + latestUser.getRealName() + " 首次登录后修改初始密码");

        return "redirect:/student/home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        UserAccount user = (UserAccount) session.getAttribute("loginUser");

        if (user != null) {
            logService.record(user, "退出登录", "用户 " + user.getUsername() + " 退出系统");
        }

        session.invalidate();

        return "redirect:/";
    }

    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        boolean hasDigit = false;
        boolean hasLower = false;
        boolean hasUpper = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);

            if (Character.isDigit(c)) {
                hasDigit = true;
            }

            if (Character.isLowerCase(c)) {
                hasLower = true;
            }

            if (Character.isUpperCase(c)) {
                hasUpper = true;
            }
        }

        return hasDigit && hasLower && hasUpper;
    }
}