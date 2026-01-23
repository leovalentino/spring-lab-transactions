package com.example.springcorelab.transaction.rollback;

import com.example.springcorelab.transaction.entity.Product;
import com.example.springcorelab.transaction.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RollbackService {
    
    private final ProductRepository productRepository;
    
    public RollbackService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    @Transactional
    public void saveWithRuntimeException() {
        Product product = new Product("RuntimeException Product", 19.99);
        productRepository.save(product);
        System.out.println("Product saved (RuntimeException scenario): " + product.getName());
        throw new RuntimeException("This is an unchecked exception - should trigger rollback");
    }
    
    @Transactional
    public void saveWithCheckedException() throws Exception {
        Product product = new Product("CheckedException Product", 29.99);
        productRepository.save(product);
        System.out.println("Product saved (CheckedException scenario): " + product.getName());
        throw new Exception("This is a checked exception - should NOT trigger rollback by default");
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void saveWithForcedRollback() throws Exception {
        Product product = new Product("Forced Rollback Product", 39.99);
        productRepository.save(product);
        System.out.println("Product saved (Forced Rollback scenario): " + product.getName());
        throw new Exception("This is a checked exception, but rollbackFor = Exception.class should trigger rollback");
    }
}
