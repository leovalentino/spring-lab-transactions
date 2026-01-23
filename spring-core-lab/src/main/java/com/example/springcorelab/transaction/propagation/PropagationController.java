package com.example.springcorelab.transaction.propagation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prop")
public class PropagationController {
    
    private final PropagationService propagationService;
    
    public PropagationController(PropagationService propagationService) {
        this.propagationService = propagationService;
    }
    
    @GetMapping("/supports/none")
    public String supportsNone() {
        System.out.println("\n=== SUPPORTS (No Active Transaction) ===");
        propagationService.testSupports();
        return "SUPPORTS called without active transaction. Check logs for Active=false.";
    }
    
    @GetMapping("/supports/active")
    public String supportsActive() {
        System.out.println("\n=== SUPPORTS (With Active Transaction) ===");
        propagationService.outerWithSupports();
        return "SUPPORTS called from within a transaction. Check logs for Active=true.";
    }
    
    @GetMapping("/notsupported")
    public String notSupported() {
        System.out.println("\n=== NOT_SUPPORTED (Suspends Active Transaction) ===");
        propagationService.outerWithNotSupported();
        return "NOT_SUPPORTED called from within a transaction. Check logs for Active=false inside method, then Active=true after.";
    }
    
    @GetMapping("/mandatory/fail")
    public String mandatoryFail() {
        System.out.println("\n=== MANDATORY (Should Fail - No Transaction) ===");
        try {
            propagationService.testMandatory();
        } catch (Exception e) {
            System.out.println("MANDATORY failed as expected: " + e.getMessage());
            return "MANDATORY failed because no transaction exists. Exception: " + e.getMessage();
        }
        return "Unexpected success";
    }
    
    @GetMapping("/mandatory/success")
    public String mandatorySuccess() {
        System.out.println("\n=== MANDATORY (Should Succeed - With Transaction) ===");
        propagationService.outerWithMandatory();
        return "MANDATORY succeeded because called from within a transaction.";
    }
    
    @GetMapping("/never/fail")
    public String neverFail() {
        System.out.println("\n=== NEVER (Should Fail - With Transaction) ===");
        try {
            propagationService.outerWithNever();
        } catch (Exception e) {
            System.out.println("NEVER failed as expected: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            return "NEVER failed because a transaction exists. Exception: " + e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        return "Unexpected success";
    }
    
    @GetMapping("/never/success")
    public String neverSuccess() {
        System.out.println("\n=== NEVER (Should Succeed - No Transaction) ===");
        propagationService.testNever();
        return "NEVER succeeded because no transaction exists.";
    }
    
    @GetMapping("/nested")
    public String nested() {
        System.out.println("\n=== NESTED (Savepoint Rollback Demo) ===");
        propagationService.outerWithNested();
        return "NESTED called from parent transaction. Check logs: Nested transaction rolled back via savepoint, parent transaction committed.";
    }
}
