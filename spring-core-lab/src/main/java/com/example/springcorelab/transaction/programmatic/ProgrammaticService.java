package com.example.springcorelab.transaction.programmatic;

import com.example.springcorelab.transaction.entity.Product;
import com.example.springcorelab.transaction.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class ProgrammaticService {
    
    private final ProductRepository productRepository;
    private final TransactionTemplate transactionTemplate;
    
    public ProgrammaticService(ProductRepository productRepository, 
                               TransactionTemplate transactionTemplate) {
        this.productRepository = productRepository;
        this.transactionTemplate = transactionTemplate;
    }
    
    public void mixedLogic() {
        // Non-transactional operation
        System.out.println("Starting heavy calculation... (non-transactional)");
        
        // Transactional operation using TransactionTemplate
        transactionTemplate.execute(status -> {
            Product product = new Product("Programmatic Transaction Product", 49.99);
            productRepository.save(product);
            System.out.println("Product saved inside transaction: " + product.getName());
            return product;
        });
        
        // Another non-transactional operation
        System.out.println("Heavy calculation completed... (non-transactional)");
    }
}
