package com.club.material.messaging.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class ApiInfoController {
    @GetMapping("/api/info")
    public Map<String, Object> info() {
        return Map.of("service", "messaging", "status", "OK");
    }
}
