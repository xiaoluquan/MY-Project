package com.fanghs.association.controller;

import com.fanghs.association.bean.User;
import com.fanghs.association.service.MessageService;
import com.fanghs.association.util.ResponseData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/message")
public class MessageController extends BaseController {

    @Autowired
    private MessageService messageService;

    /**
     * 获取用户消息列表
     * @param condition 搜索条件
     * @param session 用户会话
     */
    @GetMapping("/list")
    public ResponseData list(@RequestParam(required = false) String condition, HttpSession session) {
        User user = (User) session.getAttribute("user");
        return ResponseData.success(this.messageService.userMessage(condition, user.getId()));
    }
}