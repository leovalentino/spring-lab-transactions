package com.example.springcorelab.transaction.synchronization;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transaction/synchronization")
public class SynchronizationController {
    
    private final NotificationService notificationService;
    
    public SynchronizationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
    
    @GetMapping("/good")
    public String triggerGood() {
        try {
            notificationService.createUserWithNotification(false);
        } catch (Exception e) {
            System.out.println("Caught: " + e.getMessage());
        }
        return "Check console logs. Email should be sent after commit.";
    }
    
    @GetMapping("/good-error")
    public String triggerGoodWithError() {
        try {
            notificationService.createUserWithNotification(true);
        } catch (Exception e) {
            System.out.println("Caught: " + e.getMessage());
        }
        return "Check console logs. Email should NOT be sent because transaction rolled back.";
    }
    
    @GetMapping("/bad")
    public String triggerBad() {
        try {
            notificationService.badCreateUserWithNotification(false);
        } catch (Exception e) {
            System.out.println("Caught: " + e.getMessage());
        }
        return "Check console logs. Email sent immediately (committed).";
    }
    
    @GetMapping("/bad-error")
    public String triggerBadWithError() {
        try {
            notificationService.badCreateUserWithNotification(true);
        } catch (Exception e) {
            System.out.println("Caught: " + e.getMessage());
        }
        return "Check console logs. Email was sent immediately, but transaction rolled back - GHOST EVENT!";
    }
}
