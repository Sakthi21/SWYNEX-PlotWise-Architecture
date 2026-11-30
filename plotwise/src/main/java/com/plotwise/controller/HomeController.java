package com.plotwise.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {

        return "Welcome to PlotWise!";
    }

    @GetMapping("/status")
    public String status() {

        return "PlotWise Application is Running Successfully!";
    }
}