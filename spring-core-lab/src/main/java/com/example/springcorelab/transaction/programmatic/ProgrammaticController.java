package com.example.springcorelab.transaction.programmatic;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transaction/programmatic")
public class ProgrammaticController {
    
    private final ProgrammaticService programmaticService;
    
    public ProgrammaticController(ProgrammaticService programmaticService) {
        this.programmaticService = programmaticService;
    }
    
    @GetMapping
    public String trigger() {
        programmaticService.mixedLogic();
        return "Check console logs. The transaction scope is limited to just the database operation.";
    }
}
