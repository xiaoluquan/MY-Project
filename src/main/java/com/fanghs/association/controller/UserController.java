package com.fanghs.association.controller;

import com.fanghs.association.bean.Role;
import com.fanghs.association.bean.User;
import com.fanghs.association.service.AssociationService;
import com.fanghs.association.service.UserService;
import com.fanghs.association.util.DeptWarpper;
import com.fanghs.association.util.RedisUtils;
import com.fanghs.association.util.ResponseData;
import com.fanghs.association.util.ServiceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;


@Controller
@RequestMapping("/mgr")
public class UserController extends BaseController {

    private static String PREFIX = "/system/user/";

    @Autowired
    private UserService userService;

    @Autowired
    private AssociationService associationService;

    @Autowired
    private RedisUtils redisUtils;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @RequestMapping("/login")
    public String showLogin(HttpSession session){
        if (session.getAttribute("user")!=null){
            User user = (User) session.getAttribute("user");
            List<Role>  roleLists = this.userService.queryUserRoleList(user.getId());
            List roleId = new ArrayList();
            for (Role role : roleLists){
                roleId.add(role.getId());
            }
            if (roleId.contains(1)){
                return "index";
            }else {
                return "userindex";
            }
        }
        return "login";
    }

    /**
     * 登录
     * @param account
     * @param password
     * @param model
     * @param session
     * @return
     */
    @RequestMapping(value = "/loginIn",method = RequestMethod.POST)
    public String loginIn(String account, String password, Model model, HttpSession session){
//        User user = userService.login(account,password);
//        if(user!=null){
//            user.setPassword(null);
//            session.setAttribute("user",user);
//            return "index";
//        }else {
//            model.addAttribute("tips","用户名密码错误");
//            return "/login";
//        }
        try {
            UsernamePasswordToken uptoken = new UsernamePasswordToken(account,password);
            //读取subject
            Subject subject = SecurityUtils.getSubject();
            subject.login(uptoken);
            User user = (User)subject.getPrincipal();
            session.setAttribute("user",user);
            List<Role>  roleLists = this.userService.queryUserRoleList(user.getId());
            List roleId = new ArrayList();
            for (Role role : roleLists){
                roleId.add(role.getId());
            }
            if (roleId.contains(1)){
                return "index";
            }else {
                return "userindex";
            }

        }catch (Exception e){
            model.addAttribute("tips","用户名密码错误");
            return "login";
        }
    }

    @RequestMapping("/register")
    public String showRegister(){
        return "register";
    }

    /**
     * 注册
     * @param account
     * @param password
     * @param username
     * @param email
     * @param phone
     * @param model
     * @return
     */
    @RequestMapping(value = "/goRegister", method = RequestMethod.POST)
    public String goRegister(String account, String password, String username, String email, String phone, Model model){
        User user = new User();
        user.setAccount(account);
        user.setPassword(password);
        user.setEmail(email);
        user.setPhone(phone);
        user.setUsername(username);
        int i = this.userService.insert(user);
        if (i==-1){
            System.out.println("学号已存在");
            model.addAttribute("tips","学号已存在！！！");
        }else {
            model.addAttribute("tips","注册成功，请登录。");
        }
        return "register";
    }

    @RequestMapping("/showInfo")
    public String showInfo(){
        return PREFIX + "user_view";
    }

    /**
     * 修改个人资料
     * @param request
     * @param session
     * @return
     */
    @RequestMapping("/edit")
    @ResponseBody
    public ResponseData edit(HttpServletRequest request, HttpSession session){
        User user = new User();
        user.setId(Integer.parseInt(request.getParameter("id")));
        user.setUsername(request.getParameter("username"));
        user.setPhone(request.getParameter("phone"));
        user.setEmail(request.getParameter("email"));
        user.setAcademy(Short.parseShort(request.getParameter("academy")));
        user.setSex(Short.parseShort(request.getParameter("sex")));
        System.out.println("user:"+user.toString());
        int i =this.userService.updateUser(user);
        User user1 = this.userService.getUserByAccount(request.getParameter("account"));
        session.setAttribute("user",user1);
        return SUCCESS_TIP;
    }

    /**
     * 跳转到修改密码界面
     */
    @RequestMapping("/toUpdatePassword")
    public String toUpdatePassword() {
        return PREFIX + "user_chpwd";
    }


    /**
     * 修改密码
     * @param oldPwd
     * @param newPwd
     * @param rePwd
     * @param session
     * @return
     */
    @RequestMapping("/changePwd")
    @ResponseBody
    public ResponseData changePwd(@RequestParam String oldPwd, @RequestParam String newPwd, @RequestParam String rePwd, HttpSession session){
        if (!newPwd.equals(rePwd)) {
            throw new ServiceException(405,"两次输入密码不一致");
        }else {
            User user = (User) session.getAttribute("user");
            User user1 = this.userService.getUserByAccount(user.getAccount());
            if (oldPwd.equals(user1.getPassword())){
                User user2 = new User();
                user2.setId(user.getId());
                user2.setPassword(newPwd);
                this.userService.updateUser(user2);
                return SUCCESS_TIP;
            }else {
                throw new ServiceException(402,"原密码不正确");
            }
        }
    }

    /**
     * 退出登录
     * @param session
     * @return
     */
    @RequestMapping("/logout")
    public String logout(HttpSession session){
        session.removeAttribute("user");
        return "welcome";
    }


    /**
     * 跳转用户管理页面
     * @return
     */
    @RequestMapping("/toUserManager")
    public String userManager(){
        return PREFIX + "user";
    }


    /**
     * 查询所有人员列表
     */
    @RequestMapping("/list")
    @ResponseBody
    public Object list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) Integer deptid,
                       HttpSession session)  {
        User user =(User)session.getAttribute("user");
        if (deptid==null){
            List userAssociationTree = this.associationService.getUserAssociation(user.getId(),null);
            Map map = (Map) userAssociationTree.get(0);
            deptid = (Integer) map.get("id");
        }
        List<Map<String, Object>> users = userService.selectUsers(name,  deptid);
        return new DeptWarpper(users).wrap();
    }


//    /**
//     * 跳转到查看管理员列表的页面
//     */
//    @RequestMapping("/user_add")
//    public String addView() {
//        return PREFIX + "user_add";
//    }
//
//
//    /**
//     * 添加人员
//     */
//    @RequestMapping("/add")
//    @ResponseBody
//    public ResponseData add(HttpServletRequest request) {
//        User user = new User();
//        user.setAccount(request.getParameter("account"));
//        user.setUsername(request.getParameter("name"));
//        user.setPhone(request.getParameter("phone"));
//        user.setEmail(request.getParameter("email"));
//        user.setAvatar("https://img03.sogoucdn.com/app/a/100520093/fb41c7c77a2454f7-01eba5833e7e38bc-11cc0200d4b834a0dddb28091fd46806.jpg");
//        user.setAcademy(Short.parseShort(request.getParameter("academy")));
//        user.setSex(Short.parseShort(request.getParameter("sex")));
//        int i = this.userService.insert(user);
//        if (i==-1) {
//            throw new ServiceException(401,"该用户已经注册");
//        }
//        return SUCCESS_TIP;
//    }

}
