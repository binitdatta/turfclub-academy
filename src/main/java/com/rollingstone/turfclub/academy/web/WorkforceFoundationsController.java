package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Audience-facing, self-contained tutorial of the five foundational AI Workforce files.
 * The companion Thymeleaf page contains the exact uploaded source and line annotations.
 * No filesystem access to turfclub-erp and no execution of Python are required.
 */
@Controller
public class WorkforceFoundationsController {

    @GetMapping("/agentic-ai/workforce-foundations")
    public String workforceFoundations() {
        return "agentic-ai/workforce-foundations";
    }
}
