package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Audience-facing training on the shared Python Workforce Platform package. */
@Controller
public class PlatformInitTrainingController {
    @GetMapping("/agentic-ai/platform-init")
    public String platformInit(Model model) {
        model.addAttribute("currentPath", "/agentic-ai/platform-init");
        return "agentic-ai/platform-init";
    }
}
