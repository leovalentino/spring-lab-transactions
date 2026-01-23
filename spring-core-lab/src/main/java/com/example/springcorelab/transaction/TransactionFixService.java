package com.example.springcorelab.transaction;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionFixService {
    
    private final TransactionFixService self;
    
    public TransactionFixService(@Lazy TransactionFixService self) {
        this.self = self;
    }
    
    @Transactional
    public void outerMethod() {
        System.out.println("Fix Outer method: starting transaction");
        try {
            self.innerMethod();
        } catch (RuntimeException e) {
            System.out.println("Fix Outer method: caught exception from inner method");
        }
        System.out.println("Fix Outer method: still running");
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void innerMethod() {
        System.out.println("Fix Inner method: starting a new transaction");
        throw new RuntimeException("Forced rollback in fix");
    }
}
