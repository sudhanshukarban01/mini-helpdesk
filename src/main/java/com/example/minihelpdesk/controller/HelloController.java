



package com.example.minihelpdesk.controller;
import  java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import  org.springframework.web.bind.annotation.RequestMapping;
import  org.springframework.web.bind.annotation.RequestParam;
import  org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping ("/api")
public  class HelloController {

    @GetMapping ("/hello")
    public  Map<String,String> hello(
        @RequestParam (defaultValue  = "Mini Helpdesk") String name
    ){

        return Map.of("message","Welcome to "+name);
    }
}
