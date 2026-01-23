package com.example.springcorelab.transaction.rollback;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transaction/rollback")
public class RollbackController {
    
    private final RollbackService rollbackService;
    
    public RollbackController(RollbackService rollbackService) {
        this.rollbackService = rollbackService;
    }
    
    @GetMapping("/runtime")
    public String triggerRuntimeException() {
        try {
            rollbackService.saveWithRuntimeException();
        } catch (RuntimeException e) {
            System.out.println("Caught RuntimeException: " + e.getMessage());
        }
        return "Check console logs and database. The product should NOT be saved (rolled back).";
    }
    
    @GetMapping("/checked")
    public String triggerCheckedException() {
        try {
            rollbackService.saveWithCheckedException();
        } catch (Exception e) {
            System.out.println("Caught Exception: " + e.getMessage());
        }
        return "Check console logs and database. The product SHOULD be saved (committed).";
    }
    
    @GetMapping("/forced")
    public String triggerForcedRollback() {
        try {
            rollbackService.saveWithForcedRollback();
        } catch (Exception e) {
            System.out.println("Caught Exception: " + e.getMessage());
        }
        return "Check console logs and database. The product should NOT be saved (rolled back due to rollbackFor).";
    }
}
