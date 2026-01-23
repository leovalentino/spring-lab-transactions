package com.example.springcorelab.isolation;

import com.example.springcorelab.isolation.entity.Stock;
import com.example.springcorelab.isolation.repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IsolationService {
    
    private final StockRepository stockRepository;
    
    public IsolationService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }
    
    // Scenario A: Dirty Read (READ_UNCOMMITTED)
    @Transactional(isolation = Isolation.READ_UNCOMMITTED)
    public void updateStockSlowly(Long id, int newQuantity) {
        System.out.println("Transaction A (Dirty Write): Starting update to quantity " + newQuantity);
        Stock stock = stockRepository.findById(id).orElseThrow();
        stock.setQuantity(newQuantity);
        stockRepository.save(stock);
        System.out.println("Transaction A: Updated quantity to " + newQuantity + ", now sleeping for 10 seconds...");
        
        try {
            Thread.sleep(10000); // Sleep for 10 seconds
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Transaction A: Woke up, now throwing RuntimeException to force rollback");
        throw new RuntimeException("Forced rollback for dirty read demo");
    }
    
    @Transactional(isolation = Isolation.READ_UNCOMMITTED)
    public int readStockDirty(Long id) {
        System.out.println("Transaction B (Dirty Read): Reading quantity...");
        Stock stock = stockRepository.findById(id).orElseThrow();
        int quantity = stock.getQuantity();
        System.out.println("Transaction B: Read quantity = " + quantity);
        return quantity;
    }
    
    // Scenario B: Non-Repeatable Read (READ_COMMITTED)
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void readStockTwice(Long id) {
        System.out.println("Transaction A (Non-Repeatable Read): First read");
        Stock stock1 = stockRepository.findById(id).orElseThrow();
        int qty1 = stock1.getQuantity();
        System.out.println("Transaction A: Read 1 = " + qty1);
        
        System.out.println("Transaction A: Sleeping for 10 seconds...");
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Transaction A: Second read");
        Stock stock2 = stockRepository.findById(id).orElseThrow();
        int qty2 = stock2.getQuantity();
        System.out.println("Transaction A: Read 2 = " + qty2);
        
        if (qty1 != qty2) {
            System.out.println("Transaction A: NON-REPEATABLE READ DETECTED! Values changed between reads.");
        } else {
            System.out.println("Transaction A: No non-repeatable read detected.");
        }
    }
    
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateStockQuickly(Long id, int newQuantity) {
        System.out.println("Transaction B (Non-Repeatable Write): Updating quantity to " + newQuantity);
        Stock stock = stockRepository.findById(id).orElseThrow();
        stock.setQuantity(newQuantity);
        stockRepository.save(stock);
        System.out.println("Transaction B: Update committed immediately");
    }
    
    // Scenario C: Phantom Read
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void countStocksTwice() {
        System.out.println("Transaction A (Phantom Read): First count of stocks with quantity > 5");
        long count1 = stockRepository.countByQuantityGreaterThanFive();
        System.out.println("Transaction A: Count 1 = " + count1);
        
        System.out.println("Transaction A: Sleeping for 10 seconds...");
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Transaction A: Second count of stocks with quantity > 5");
        long count2 = stockRepository.countByQuantityGreaterThanFive();
        System.out.println("Transaction A: Count 2 = " + count2);
        
        if (count1 != count2) {
            System.out.println("Transaction A: PHANTOM READ DETECTED! Row count changed between reads.");
        } else {
            System.out.println("Transaction A: No phantom read detected.");
        }
    }
    
    @Transactional
    public void insertNewStock(String productName, int quantity) {
        System.out.println("Transaction B (Phantom Insert): Inserting new stock: " + productName + " with quantity " + quantity);
        Stock stock = new Stock(productName, quantity);
        stockRepository.save(stock);
        System.out.println("Transaction B: Insert committed");
    }
    
    // Helper method to initialize data
    @Transactional
    public void initializeData() {
        if (stockRepository.count() == 0) {
            Stock stock = new Stock("Notebook", 10);
            stockRepository.save(stock);
            System.out.println("Initialized stock: Notebook with quantity 10");
        }
    }
}
