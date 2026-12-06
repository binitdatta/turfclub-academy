package com.rollingstone.turfclub.academy.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.rollingstone.turfclub.academy.AcademyProperties;
import com.rollingstone.turfclub.academy.demo.DemoModel.Act;
import com.rollingstone.turfclub.academy.demo.WorkforceDemoScript;

/**
 * GET /demo-guide/workforce - the step-by-step AI Workforce demo: Rex the AI Stores Replenisher and Cleo the AI
 * Collections Officer, a human-in-the-loop approval, the proof in the ERP, guardrails and the audit / cost trail.
 * Links open the running apps on academy.erp-host (workforce 8121, portal 8101, purchasing 8111).
 */
@Controller
public class WorkforceDemoGuideController {

    private final AcademyProperties properties;

    public WorkforceDemoGuideController(AcademyProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/demo-guide/workforce")
    public String workforce(Model model) {
        String host = "http://" + properties.erpHost();
        String workforce = host + ":8121";
        List<Act> acts = WorkforceDemoScript.acts(
                new WorkforceDemoScript.Links(workforce, host + ":8101", host + ":8111", host + ":8110"));
        model.addAttribute("workforceUrl", workforce);
        model.addAttribute("users", WorkforceDemoScript.USERS);
        model.addAttribute("setup", WorkforceDemoScript.setup());
        model.addAttribute("acts", acts);
        model.addAttribute("stepCount", WorkforceDemoScript.stepCount(acts));
        return "demo-guide/workforce";
    }
}
