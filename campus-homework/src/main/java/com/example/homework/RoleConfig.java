package com.example.homework;

import com.example.homework.entity.UserAccount;
import com.example.homework.repository.UserRepository;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class RoleConfig implements WebMvcConfigurer {
    private final UserRepository users;

    public RoleConfig(UserRepository users) {
        this.users = users;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Reload class membership and revoke sessions after deletion or password reset.
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                                     Object handler) throws Exception {
                HttpSession session = request.getSession(false);
                UserAccount user = session == null ? null : (UserAccount) session.getAttribute("loginUser");
                if (user == null) return true;
                UserAccount current = users.findById(user.getId()).orElse(null);
                if (current == null || !current.getPassword().equals(user.getPassword())) {
                    session.invalidate();
                    response.sendRedirect(request.getContextPath() + "/");
                    return false;
                }
                session.setAttribute("loginUser", current);
                return true;
            }
        }).addPathPatterns("/teacher/**", "/student/**", "/change-password");
        registry.addInterceptor(require("TEACHER")).addPathPatterns("/teacher/**");
        registry.addInterceptor(require("STUDENT")).addPathPatterns("/student/**");
    }

    private HandlerInterceptor require(String role) {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                                     Object handler) throws Exception {
                HttpSession session = request.getSession(false);
                UserAccount user = session == null ? null : (UserAccount)session.getAttribute("loginUser");
                if (user == null) {
                    response.sendRedirect(request.getContextPath() + "/");
                    return false;
                }
                if (!role.equals(user.getRole())) {
                    response.sendError(403);
                    return false;
                }
                if ("STUDENT".equals(role) && !Boolean.TRUE.equals(user.getPasswordChanged())) {
                    response.sendRedirect(request.getContextPath() + "/change-password");
                    return false;
                }
                return true;
            }
        };
    }
}
