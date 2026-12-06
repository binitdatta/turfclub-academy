package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Academy-only, read-only training page for the Rex replenisher Python package. */
@Controller
public class ReplenisherCodeTrainingController {
    @GetMapping("/agentic-ai/replenisher-code")
    public String show(Model model) {
        model.addAttribute("currentPath", "/agentic-ai/replenisher-code");
        return "agentic-ai/replenisher-code";
    }
}
