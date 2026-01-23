package com.example.springcorelab.transaction.propagation;

import com.example.springcorelab.transaction.entity.Product;
import com.example.springcorelab.transaction.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class PropagationService {
    
    private final ProductRepository productRepository;
    
    public PropagationService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    private void logTxStatus(String methodLabel) {
        String txName = TransactionSynchronizationManager.getCurrentTransactionName();
        boolean isActive = TransactionSynchronizationManager.isActualTransactionActive();
        System.out.println(methodLabel + " | Transaction Name: " + txName + " | Active: " + isActive);
    }
    
    @Transactional(propagation = Propagation.SUPPORTS)
    public void testSupports() {
        logTxStatus("SUPPORTS");
        // Dummy DB operation
        Product product = new Product("Supports Product", 9.99);
        productRepository.save(product);
        System.out.println("SUPPORTS: Product saved");
    }
    
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void testNotSupported() {
        logTxStatus("NOT_SUPPORTED");
        // Dummy DB operation
        Product product = new Product("Not Supported Product", 14.99);
        productRepository.save(product);
        System.out.println("NOT_SUPPORTED: Product saved");
    }
    
    @Transactional(propagation = Propagation.MANDATORY)
    public void testMandatory() {
        logTxStatus("MANDATORY");
        Product product = new Product("Mandatory Product", 24.99);
        productRepository.save(product);
        System.out.println("MANDATORY: Product saved");
    }
    
    @Transactional(propagation = Propagation.NEVER)
    public void testNever() {
        logTxStatus("NEVER");
        Product product = new Product("Never Product", 34.99);
        productRepository.save(product);
        System.out.println("NEVER: Product saved");
    }
    
    @Transactional(propagation = Propagation.NESTED)
    public void testNested() {
        logTxStatus("NESTED");
        Product product = new Product("Nested Product", 44.99);
        productRepository.save(product);
        System.out.println("NESTED: Product saved");
        // Throw exception to test savepoint rollback
        throw new RuntimeException("Nested transaction exception for savepoint rollback");
    }
    
    @Transactional
    public void outerWithSupports() {
        logTxStatus("outerWithSupports (start)");
        testSupports();
        logTxStatus("outerWithSupports (end)");
    }
    
    @Transactional
    public void outerWithNotSupported() {
        logTxStatus("outerWithNotSupported (start)");
        testNotSupported();
        logTxStatus("outerWithNotSupported (end)");
    }
    
    @Transactional
    public void outerWithMandatory() {
        logTxStatus("outerWithMandatory (start)");
        testMandatory();
        logTxStatus("outerWithMandatory (end)");
    }
    
    @Transactional
    public void outerWithNever() {
        logTxStatus("outerWithNever (start)");
        try {
            testNever();
        } catch (Exception e) {
            System.out.println("outerWithNever: Caught exception from NEVER: " + e.getMessage());
        }
        logTxStatus("outerWithNever (end)");
    }
    
    @Transactional
    public void outerWithNested() {
        logTxStatus("outerWithNested (start)");
        try {
            testNested();
        } catch (Exception e) {
            System.out.println("outerWithNested: Caught exception from NESTED: " + e.getMessage());
        }
        // Save another product to show parent transaction continues
        Product parentProduct = new Product("Parent Product after nested", 54.99);
        productRepository.save(parentProduct);
        System.out.println("outerWithNested: Parent product saved after nested exception");
        logTxStatus("outerWithNested (end)");
    }
}
