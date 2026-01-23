package com.example.springcorelab.transaction;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transaction")
public class TransactionLabController {
    
    private final TransactionService transactionService;
    private final TransactionFixService transactionFixService;
    
    public TransactionLabController(TransactionService transactionService, 
                                    TransactionFixService transactionFixService) {
        this.transactionService = transactionService;
        this.transactionFixService = transactionFixService;
    }
    
    @GetMapping("/trap")
    public String triggerTrap() {
        System.out.println("\n=== Transaction Trap Scenario ===");
        transactionService.outerMethod();
        return "Check console logs. The inner method's transaction won't be separate because it's called directly on 'this'.";
    }
    
    @GetMapping("/fix")
    public String triggerFix() {
        System.out.println("\n=== Transaction Fix Scenario ===");
        transactionFixService.outerMethod();
        return "Check console logs. The inner method's transaction should be separate (REQUIRES_NEW) because it's called through the proxy.";
    }
}
