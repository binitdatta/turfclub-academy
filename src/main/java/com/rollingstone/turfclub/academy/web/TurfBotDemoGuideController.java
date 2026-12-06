package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.rollingstone.turfclub.academy.AcademyProperties;
import com.rollingstone.turfclub.academy.demo.TurfBotDemoScript;

/**
 * GET /demo-guide/turfbot - the step-by-step TurfBot demo, following chatbot/README_PROMPTS.md in turfclub-erp:
 * 95 English prompts in 18 sections (14 ERP modules, cross-module plans, audit, access checks, robustness), the
 * five-minute tour and the demo users. Links open the running TurfBot on academy.erp-host, port 8120.
 */
@Controller
public class TurfBotDemoGuideController {

    private final AcademyProperties properties;

    public TurfBotDemoGuideController(AcademyProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/demo-guide/turfbot")
    public String turfbot(Model model) {
        String chatbot = "http://" + properties.erpHost() + ":8120";
        model.addAttribute("chatbotUrl", chatbot);
        model.addAttribute("chatUrl", chatbot + "/chat");
        model.addAttribute("users", TurfBotDemoScript.USERS);
        model.addAttribute("setup", TurfBotDemoScript.setup(chatbot));
        model.addAttribute("sections", TurfBotDemoScript.SECTIONS);
        model.addAttribute("tour", TurfBotDemoScript.TOUR.stream().map(TurfBotDemoScript::prompt).toList());
        model.addAttribute("promptCount", TurfBotDemoScript.promptCount());
        return "demo-guide/turfbot";
    }
}
