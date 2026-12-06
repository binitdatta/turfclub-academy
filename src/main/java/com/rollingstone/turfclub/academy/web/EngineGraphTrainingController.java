package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Audience-facing Python LangGraph engine training page. */
@Controller
public class EngineGraphTrainingController {

    @GetMapping("/agentic-ai/engine-graph")
    public String engineGraph(Model model) {
        model.addAttribute("currentPath", "/agentic-ai/engine-graph");
        return "agentic-ai/engine-graph";
    }
}
