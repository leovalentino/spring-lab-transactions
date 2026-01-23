package com.example.springcorelab.isolation;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final IsolationService isolationService;
    
    public DataInitializer(IsolationService isolationService) {
        this.isolationService = isolationService;
    }
    
    @Override
    public void run(String... args) throws Exception {
        isolationService.initializeData();
    }
}
