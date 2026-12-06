package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Audience-facing Python source walkthrough; no ERP connections or mutations. */
@Controller
public class EmployeeCommonTrainingController {
    @GetMapping("/agentic-ai/employee-common")
    public String employeeCommon(Model model) {
        model.addAttribute("currentPath", "/agentic-ai/employee-common");
        return "agentic-ai/employee-common";
    }
}
