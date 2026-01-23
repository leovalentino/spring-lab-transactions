package com.example.springcorelab.transaction.synchronization;

import com.example.springcorelab.transaction.entity.User;
import com.example.springcorelab.transaction.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class NotificationService {
    
    private final UserRepository userRepository;
    
    public NotificationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Transactional
    public void createUserWithNotification(boolean simulateError) {
        // Save user
        User user = new User("testUser", "test@example.com");
        userRepository.save(user);
        System.out.println("User saved: " + user.getUsername());
        
        // Register synchronization to send email after commit
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                System.out.println("EMAIL SENT to " + user.getEmail() + " (after commit)");
            }
        });
        
        // Bad implementation: sending email immediately (wrong!)
        System.out.println("BAD IMPLEMENTATION: Email would be sent here immediately, even if transaction rolls back");
        
        if (simulateError) {
            throw new RuntimeException("Simulating an error after registering synchronization");
        }
    }
    
    @Transactional
    public void badCreateUserWithNotification(boolean simulateError) {
        User user = new User("badUser", "bad@example.com");
        userRepository.save(user);
        System.out.println("User saved: " + user.getUsername());
        
        // Bad: sending notification immediately
        System.out.println("BAD: EMAIL SENT immediately to " + user.getEmail());
        
        if (simulateError) {
            throw new RuntimeException("Simulating an error after sending email");
        }
    }
}
