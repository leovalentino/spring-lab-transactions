package com.example.springcorelab.virtual;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/virtual")
public class LoadTestController {
    
    @GetMapping
    public String trigger() throws InterruptedException {
        String threadName = Thread.currentThread().toString();
        System.out.println("Current thread: " + threadName);
        
        // Check if it's a virtual thread
        boolean isVirtual = Thread.currentThread().isVirtual();
        System.out.println("Is virtual thread: " + isVirtual);
        
        // Sleep for 1 second
        Thread.sleep(1000);
        
        return "Thread info: " + threadName + " | Virtual: " + isVirtual;
    }
}
