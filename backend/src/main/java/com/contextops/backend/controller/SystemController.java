
package com.contextops.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SystemController {

    @GetMapping("/health")
    public Map<String, String> health() {

        return Map.of(
                "application", "ContextOps",
                "status", "Running",
                "message", "ContextOps backend is working!"
        );
    }
}
