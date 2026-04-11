package com.fanghs.association.controller;

import com.fanghs.association.bean.Role;
import com.fanghs.association.bean.User;
import com.fanghs.association.service.AssociationService;
import com.fanghs.association.service.UserService;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.ResponseData;
import com.fanghs.association.util.ServiceException;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController extends BaseController {

    @Autowired
    private UserService userService;

    @Autowired
    private AssociationService associationService;

    @PostMapping("/login")
    public ResponseData login(@RequestParam String account,
                              @RequestParam String password,
                              HttpSession session) {
        try {
            UsernamePasswordToken uptoken = new UsernamePasswordToken(account, password);
            Subject subject = SecurityUtils.getSubject();
            subject.login(uptoken);
            User user = (User) subject.getPrincipal();
            if (user != null) {
                user.setPassword(null);
                session.setAttribute("user", user);
            }
            List<Integer> roleIds = getUserRoleIds(user.getId());
            return ResponseData.success(new LoginResponse(user, roleIds.contains(1) ? "admin" : "user"));
        } catch (Exception e) {
            return ResponseData.error(401, "账号或密码错误");
        }
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseData register(@RequestParam String account,
                                 @RequestParam String password,
                                 @RequestParam String username,
                                 @RequestParam String email,
                                 @RequestParam String phone) {
        User existUser = this.userService.getUserByAccount(account);
        if (existUser != null) {
            return ResponseData.error(402, "学号已存在");
        }
        User user = new User();
        user.setAccount(account);
        user.setPassword(password);
        user.setEmail(email);
        user.setPhone(phone);
        user.setUsername(username);
        int i = this.userService.insert(user);
        if (i == -1) {
            return ResponseData.error(402, "注册失败");
        }
        return ResponseData.success("注册成功，请登录");
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/me")
    public ResponseData me(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseData.error(401, "未登录");
        }
        user.setPassword(null);
        List<Integer> roleIds = getUserRoleIds(user.getId());
        return ResponseData.success(new LoginResponse(user, roleIds.contains(1) ? "admin" : "user"));
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public ResponseData logout(HttpSession session) {
        try {
            SecurityUtils.getSubject().logout();
        } catch (Exception ignored) {
        }
        session.removeAttribute("user");
        return ResponseData.success();
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/edit")
    public ResponseData edit(HttpServletRequest request, HttpSession session) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return ResponseData.error(401, "未登录");
        }
        User user = new User();
        user.setId(sessionUser.getId());
        user.setUsername(request.getParameter("username"));
        user.setPhone(request.getParameter("phone"));
        user.setEmail(request.getParameter("email"));
        user.setAcademy(Short.parseShort(request.getParameter("academy")));
        user.setSex(Short.parseShort(request.getParameter("sex")));
        this.userService.updateUser(user);
        User updatedUser = this.userService.getUserByAccount(sessionUser.getAccount());
        updatedUser.setPassword(null);
        session.setAttribute("user", updatedUser);
        return SUCCESS_TIP;
    }

    /**
     * 修改密码
     */
    @PutMapping("/changePwd")
    public ResponseData changePwd(@RequestParam String oldPwd,
                                  @RequestParam String newPwd,
                                  @RequestParam String rePwd,
                                  HttpSession session) {
        if (!newPwd.equals(rePwd)) {
            return ResponseData.error(405, "两次输入密码不一致");
        }
        User user = (User) session.getAttribute("user");
        User user1 = this.userService.getUserByAccount(user.getAccount());
        if (oldPwd.equals(user1.getPassword())) {
            User user2 = new User();
            user2.setId(user.getId());
            user2.setPassword(newPwd);
            this.userService.updateUser(user2);
            return SUCCESS_TIP;
        } else {
            return ResponseData.error(402, "原密码不正确");
        }
    }

    /**
     * 获取用户列表
     */
    @GetMapping("/list")
    public Object list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) Integer deptid,
                       HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseData.error(401, "未登录");
        }
        if (deptid == null) {
            List userAssociationTree = this.associationService.getUserAssociation(user.getId(), null);
            if (userAssociationTree == null || userAssociationTree.isEmpty()) {
                return ResponseData.error(403, "暂无权限");
            }
            Map map = (Map) userAssociationTree.get(0);
            deptid = (Integer) map.get("id");
        }
        List<Map<String, Object>> users = userService.selectUsers(name, deptid);
        return new DeptWarpper(users).wrap();
    }

    private List<Integer> getUserRoleIds(int userId) {
        List<Role> roleLists = this.userService.queryUserRoleList(userId);
        List<Integer> roleId = new ArrayList<>();
        for (Role role : roleLists) {
            roleId.add(role.getId());
        }
        return roleId;
    }

    public static class LoginResponse {
        public User user;
        public String role;

        public LoginResponse(User user, String role) {
            this.user = user;
            this.role = role;
        }
    }
}