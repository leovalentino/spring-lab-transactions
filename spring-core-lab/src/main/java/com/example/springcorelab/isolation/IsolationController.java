package com.example.springcorelab.isolation;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/isolation")
public class IsolationController {
    
    private final IsolationService isolationService;
    
    public IsolationController(IsolationService isolationService) {
        this.isolationService = isolationService;
        // Initialize data on startup
        isolationService.initializeData();
    }
    
    // Scenario A: Dirty Read
    @PostMapping("/dirty-read/start")
    public String startDirtyRead() {
        new Thread(() -> {
            try {
                isolationService.updateStockSlowly(1L, 999);
            } catch (Exception e) {
                System.out.println("Transaction A rolled back as expected: " + e.getMessage());
            }
        }).start();
        return "Dirty write started (will sleep 10s then rollback). Run GET /api/isolation/dirty-read/read in another terminal while it's sleeping.";
    }
    
    @GetMapping("/dirty-read/read")
    public String readDirty() {
        int quantity = isolationService.readStockDirty(1L);
        return "Read quantity: " + quantity + " (should be 999 if read during the 10s sleep, even though it will be rolled back)";
    }
    
    // Scenario B: Non-Repeatable Read
    @PostMapping("/non-repeatable/start")
    public String startNonRepeatableRead() {
        new Thread(() -> {
            isolationService.readStockTwice(1L);
        }).start();
        return "Non-repeatable read test started (will sleep 10s between reads). Run POST /api/isolation/non-repeatable/update in another terminal immediately.";
    }
    
    @PostMapping("/non-repeatable/update")
    public String updateForNonRepeatable() {
        isolationService.updateStockQuickly(1L, 50);
        return "Stock updated to 50. Check the logs of the first transaction to see if non-repeatable read occurred.";
    }
    
    // Scenario C: Phantom Read
    @PostMapping("/phantom/start")
    public String startPhantomRead() {
        new Thread(() -> {
            isolationService.countStocksTwice();
        }).start();
        return "Phantom read test started (will sleep 10s between counts). Run POST /api/isolation/phantom/insert in another terminal immediately.";
    }
    
    @PostMapping("/phantom/insert")
    public String insertForPhantom() {
        isolationService.insertNewStock("Tablet", 20);
        return "New stock inserted (Tablet, quantity 20). Check the logs of the first transaction to see if phantom read occurred.";
    }
    
    // Reset data endpoint
    @PostMapping("/reset")
    public String reset() {
        // For simplicity, we'll just reinitialize
        // In a real scenario, we might want to clear and recreate
        isolationService.initializeData();
        return "Data reset to initial state (Notebook with quantity 10)";
    }
}
