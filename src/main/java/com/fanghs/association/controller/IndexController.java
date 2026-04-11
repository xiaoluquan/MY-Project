package com.fanghs.association.controller;

import com.fanghs.association.util.ResponseData;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class IndexController {

    @GetMapping("/health")
    public ResponseData health() {
        return ResponseData.success("ok");
    }
}





