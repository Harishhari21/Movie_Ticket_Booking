package com.ciniticket.controller.public_view;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PolicyController {

    @GetMapping("/privacy-policy")
    public String privacyPolicy() {
        return "public/privacy-policy";
    }

    @GetMapping("/terms")
    public String terms() {
        return "public/terms";
    }

    @GetMapping("/cancellation-policy")
    public String cancellationPolicy() {
        return "public/cancellation-policy";
    }
}
