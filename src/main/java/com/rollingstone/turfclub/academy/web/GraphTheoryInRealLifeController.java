package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Audience-facing prerequisite lesson for the LangGraph source walkthrough. */
@Controller
public class GraphTheoryInRealLifeController {

    @GetMapping("/agentic-ai/graph-theory-in-real-life")
    public String graphTheoryInRealLife() {
        return "agentic-ai/graph-theory-in-real-life";
    }
}
