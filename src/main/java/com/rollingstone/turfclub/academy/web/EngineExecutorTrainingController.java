package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Educational explanation of the governed AI Workforce tool execution layer. */
@Controller
public class EngineExecutorTrainingController {

    @GetMapping("/agentic-ai/engine-executor")
    public String engineExecutor() {
        return "agentic-ai/engine-executor";
    }
}
