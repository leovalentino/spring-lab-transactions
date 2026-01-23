package com.example.springcorelab.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {
    
    @Transactional
    public void outerMethod() {
        System.out.println("Outer method: starting transaction");
        try {
            innerMethod();
        } catch (RuntimeException e) {
            System.out.println("Outer method: caught exception from inner method");
        }
        System.out.println("Outer method: still running");
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void innerMethod() {
        System.out.println("Inner method: should start a new transaction");
        throw new RuntimeException("Forced rollback");
    }
}
