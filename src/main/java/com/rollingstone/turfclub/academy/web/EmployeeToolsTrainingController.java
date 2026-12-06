package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Academy-only, audience-facing documentation of the Python AI employee tool framework. */
@Controller
public class EmployeeToolsTrainingController {

    @GetMapping("/agentic-ai/employee-tools")
    public String employeeTools(Model model) {
        model.addAttribute("currentPath", "/agentic-ai/employee-tools");
        return "agentic-ai/employee-tools";
    }
}
