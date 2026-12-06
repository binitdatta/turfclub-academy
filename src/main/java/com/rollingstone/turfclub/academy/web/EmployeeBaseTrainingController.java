package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Audience-facing walkthrough of the shared AI employee contract. */
@Controller
public class EmployeeBaseTrainingController {
    @GetMapping("/agentic-ai/employee-base")
    public String employeeBase(Model model) {
        model.addAttribute("currentPath", "/agentic-ai/employee-base");
        return "agentic-ai/employee-base";
    }
}
