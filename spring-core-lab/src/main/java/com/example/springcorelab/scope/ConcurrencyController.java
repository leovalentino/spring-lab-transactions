package com.example.springcorelab.scope;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/concurrency")
public class ConcurrencyController {
    
    private final UserContext userContext;
    private final ExecutorService executorService;
    
    public ConcurrencyController(UserContext userContext) {
        this.userContext = userContext;
        // Create a custom ThreadPoolExecutor with bounded queue
        this.executorService = new ThreadPoolExecutor(
            2, 4, 60, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(10)
        );
    }
    
    @GetMapping
    public String trigger() throws InterruptedException {
        System.out.println("Main request thread - UserContext UUID: " + userContext.getUuid());
        
        // Try to access in background thread
        executorService.submit(() -> {
            try {
                // This will likely fail or show issues because request-scoped beans are tied to the HTTP request thread
                System.out.println("Background thread - Trying to access UserContext UUID: " + userContext.getUuid());
            } catch (Exception e) {
                System.out.println("Background thread - Error accessing UserContext: " + e.getMessage());
            }
        });
        
        // Sleep to simulate processing
        Thread.sleep(2000);
        
        return "Check console logs. The background thread may not be able to access the request-scoped bean properly.";
    }
}
