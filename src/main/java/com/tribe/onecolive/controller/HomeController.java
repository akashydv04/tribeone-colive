package com.tribe.onecolive.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/home")
    public String showHomePage() {
        return """
                <!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Dummy Web Page</title>
    <style>
      body {
        font-family: Arial, sans-serif;
        background-color: #f4f4f4;
        text-align: center;
        margin-top: 50px;
      }
      h1 {
        color: #333;
      }
      p {
        color: #666;
      }
    </style>
  </head>
  <body>
    <h1>Welcome to the Dummy Web Page!</h1>
    <p>This is a simple web page served from Spring Boot.</p>
    <p>Enjoy learning Spring Boot with static content serving!</p>
  </body>
</html>

                """; // This will resolve to src/main/resources/static/index.html
    }
}

