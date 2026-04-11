package com.fanghs.association.controller.api;

import com.fanghs.association.bean.User;
import com.fanghs.association.util.ResponseData;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    @PostMapping("/login")
    public ResponseData login(@RequestParam String account,
                              @RequestParam String password,
                              HttpServletRequest request) {
        try {
            Subject subject = SecurityUtils.getSubject();
            subject.login(new UsernamePasswordToken(account, password));
            User user = (User) subject.getPrincipal();
            if (user != null) {
                // 避免把密码回传给前端
                user.setPassword(null);
                HttpSession session = request.getSession(true);
                session.setAttribute("user", user);
            }
            return ResponseData.success(user);
        } catch (Exception e) {
            return ResponseData.error(401, "账号或密码错误");
        }
    }

    @GetMapping("/me")
    public ResponseData me(HttpServletRequest request) {
        Subject subject = SecurityUtils.getSubject();
        Object principal = subject.getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            user.setPassword(null);
            return ResponseData.success(user);
        }

        Object sessionUser = request.getSession(false) != null ? request.getSession(false).getAttribute("user") : null;
        if (sessionUser instanceof User) {
            User user = (User) sessionUser;
            user.setPassword(null);
            return ResponseData.success(user);
        }

        return ResponseData.error(401, "未登录");
    }

    @PostMapping("/logout")
    public ResponseData logout(HttpServletRequest request) {
        try {
            SecurityUtils.getSubject().logout();
        } catch (Exception ignored) {
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("user");
        }
        return ResponseData.success();
    }
}
