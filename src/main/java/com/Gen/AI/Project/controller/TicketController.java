package com.Gen.AI.Project.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.Gen.AI.Project.model.SecurityAlert;
import com.Gen.AI.Project.service.AIService;

import java.util.Map;

@RestController
@RequestMapping("/api/security")
public class TicketController {

    @Autowired
    private AIService service;

    @PostMapping("/analyze")
    public SecurityAlert analyze(@RequestBody Map<String, Object> payload) throws Exception {
        return service.analyzeAlert(payload);
    }
}