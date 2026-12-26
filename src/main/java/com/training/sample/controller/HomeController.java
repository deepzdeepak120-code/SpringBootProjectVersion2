
package com.training.sample.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@io.swagger.v3.oas.annotations.Hidden // serves the static home page; not part of the REST API
@Controller
public class HomeController {

    @GetMapping ("/")
    public String routing() {
        return "forward:/home.html";
    }
}