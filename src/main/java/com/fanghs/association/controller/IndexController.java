package com.fanghs.association.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class IndexController {

    @RequestMapping(value = {"/", "/index"})
    public String index() {
        return "forward:/index.html";
    }

    @RequestMapping("/welcome")
    public String welcome() {
        return "welcome";
    }

    @RequestMapping("/ai-chat")
    public String aiChat() {
        return "forward:/index.html";  // Vue 页面
    }

    @RequestMapping("/blackboard")
    public String blackboard() {
        return "overview";
    }

    @RequestMapping("/api/health")
    @ResponseBody
    public String health() {
        return "{\"status\":\"ok\"}";
    }
}





