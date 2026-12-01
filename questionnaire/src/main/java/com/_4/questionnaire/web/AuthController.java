package com._4.questionnaire.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

// MVC controller for displaying the login page.
@Controller 
@RequestMapping("/auth")
public class AuthController {

    // Displays the login page.
    @RequestMapping("/login")
    public String login(){
        return "login.html";
    }
}
