package com.fanghs.association.controller;

import com.fanghs.association.bean.User;
import com.fanghs.association.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;

@RequestMapping("/message")
@Controller
public class MessageController extends BaseController{

    @Autowired
    private MessageService messageService;

    private String PREFIX = "/system/message/";

    /**
     * 跳转到留言管理首页
     */
    @RequestMapping("")
    public String index() {
        return PREFIX + "message";
    }


    /**
     * 获取留言管理列表
     */
    @RequestMapping(value = "/list")
    @ResponseBody
    public Object list(String condition, HttpSession session) {
        User user = (User)session.getAttribute("user");
        return this.messageService.userMessage(condition,user.getId());
    }


}
