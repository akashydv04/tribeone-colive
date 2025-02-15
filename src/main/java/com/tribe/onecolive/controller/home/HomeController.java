package com.tribe.onecolive.controller.home;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "index";  // No need to add .html, Spring Boot will resolve it
    }
}