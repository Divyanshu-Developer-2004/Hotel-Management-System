package com.hotel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
 
import java.util.Map;
 
@Controller
public class MemberViewController {
 
    // Map of member slug -> full name
    private static final Map<String, String> MEMBERS = Map.of(
        "divyanshu",  "Divyanshu Choudhary",
        "sombit",     "Sombit Biswas",
        "sahil",      "Sahil Ghosh",
        "krishnendu", "Krishnendu Pal Chaudhuri",
        "subhomoy",   "Subhomoy Ganguly"
    );
 
    @GetMapping("/")
    public String home() {
        return "index";
    }

    /** Full-screen view for API responses (opened from Member console after each call). */
    @GetMapping("/api-response")
    public String apiResponseView() {
        return "ApiResponseView";
    }
 
    @GetMapping("/member/{name}")
    public String memberPage(@PathVariable String name, Model model) {
        String fullName = MEMBERS.getOrDefault(name.toLowerCase(), "Unknown Member");
        model.addAttribute("member", name.toLowerCase());
        model.addAttribute("memberFullName", fullName);
        return "Member";
    }
}
 
