package com.cg.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class HelloController {
	 @GetMapping("/hello")
	    public String hello(Model model) {   
	        model.addAttribute("message", "Hello, World!");
	        return "Hello"; 
	    }
	 // Secure text endpoints
	    @GetMapping("/secure/hello")
	    public String secureHello(Model model) {
	        model.addAttribute("message", "Hello! This endpoint is secure. You are authenticated.");
	        return "Hello";
	    }

	    @GetMapping("/secure/admin")
	    public String adminOnly(Model model) {
	        model.addAttribute("message", "Hello Admin! This endpoint is restricted to ADMIN role.");
	        return "Hello";
	    }
}
