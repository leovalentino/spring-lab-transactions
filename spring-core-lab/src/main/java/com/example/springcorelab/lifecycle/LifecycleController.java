package com.example.springcorelab.lifecycle;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lifecycle")
public class LifecycleController {
    
    private final LifecycleBean lifecycleBean;
    
    public LifecycleController(LifecycleBean lifecycleBean) {
        this.lifecycleBean = lifecycleBean;
    }
    
    @GetMapping
    public String trigger() {
        return "Check the console logs to see the bean lifecycle order during startup. The lifecycle methods were already called during application startup.";
    }
}
