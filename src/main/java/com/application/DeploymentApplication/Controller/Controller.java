package com.application.DeploymentApplication.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("app/v1/users")
public class Controller {
    @GetMapping("/user")
    public String getUser(){
        return "Users";
    }
}
