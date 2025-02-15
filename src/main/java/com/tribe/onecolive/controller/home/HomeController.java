package com.tribe.onecolive.controller.home;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/") // Or @GetMapping if you don't have @RequestMapping at class level
    public String index() {
        return "index"; // Thymeleaf will look for index.html in the templates directory
    }
}
