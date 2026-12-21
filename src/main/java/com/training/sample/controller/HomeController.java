
package com.training.sample.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller 
public class HomeController {

    @GetMapping ("/")
    public String routing() {
        return "forward:/home.html";
    }
}