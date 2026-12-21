package com.intelliedu.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/test")
    public Map<String, Object> test() {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("code", 200);
        result.put("message", "IntelliEdu 系统启动成功！");
        result.put("data", null);

        return result;
    }
}