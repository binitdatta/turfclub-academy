package com.rollingstone.turfclub.academy.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serves the existing repeatable workforce demo guide Thymeleaf template. */
@Controller
public class WorkforceRepeatableController {

    @GetMapping("/demo-guide/workforce-repeatable")
    public String workforceRepeatable() {
        return "demo-guide/workforce-repeatable";
    }
}
