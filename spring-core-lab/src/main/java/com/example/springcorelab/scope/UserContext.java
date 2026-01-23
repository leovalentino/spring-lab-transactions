package com.example.springcorelab.scope;

import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

@Component
@Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class UserContext {
    private final String uuid;
    
    public UserContext() {
        this.uuid = UUID.randomUUID().toString();
        System.out.println("Created UserContext with UUID: " + uuid);
    }
    
    public String getUuid() {
        return uuid;
    }
}
