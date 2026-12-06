package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Audience-facing lesson on the shared AI Workforce token accounting layer. */
@Controller
public class EngineUsageTrainingController {

    @GetMapping("/agentic-ai/engine-usage")
    public String engineUsage() {
        return "agentic-ai/engine-usage";
    }
}
